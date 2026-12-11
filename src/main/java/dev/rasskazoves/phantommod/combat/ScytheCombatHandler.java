package dev.rasskazoves.phantommod.combat;

import dev.rasskazoves.phantommod.registry.ModItems;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Scythe combat prototype.
 *
 * Every second consecutive hit on the same target within 40 player ticks is
 * empowered. Holding the Phantom Hand in the offhand additionally enables
 * the scythe's lifesteal, food and repair bonuses.
 */
public final class ScytheCombatHandler {
    private static final int COMBO_WINDOW_TICKS = 40;
    private static final float SECOND_HIT_MULTIPLIER = 1.5F;
    private final Map<Player, ComboState> combos = new WeakHashMap<>();

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }

        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(ModItems.SCYTHE.get())) {
            combos.remove(player);
            return;
        }

        int now = player.tickCount;
        UUID targetId = event.getEntity().getUUID();
        ComboState previous = combos.get(player);
        boolean continuing = previous != null
                && previous.targetId.equals(targetId)
                && now - previous.lastHitTick <= COMBO_WINDOW_TICKS;

        int hitNumber = continuing ? previous.hitNumber + 1 : 1;
        combos.put(player, new ComboState(targetId, now, hitNumber));

        // The second strike in a short uninterrupted sequence deals 50% more damage.
        if (hitNumber % 2 == 0) {
            event.setAmount(event.getAmount() * SECOND_HIT_MULTIPLIER);
        }

        if (!player.getOffhandItem().is(ModItems.PHANTOM_HAND.get())) {
            return;
        }

        float damageDealt = event.getAmount();
        if (damageDealt <= 0.0F) {
            return;
        }

        player.heal(damageDealt * 0.25F);
        player.getFoodData().eat(1, 0.0F);
        weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - 50));
    }

    private record ComboState(UUID targetId, int lastHitTick, int hitNumber) {}
}
