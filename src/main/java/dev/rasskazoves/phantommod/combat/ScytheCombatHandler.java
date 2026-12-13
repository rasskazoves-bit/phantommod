package dev.rasskazoves.phantommod.combat;

import dev.rasskazoves.phantommod.registry.ModItems;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Scythe combat effects implemented on Forge's 1.21.11 LivingDamageEvent.
 * The event is deliberately used instead of older cancellable attack hooks.
 */
public final class ScytheCombatHandler {
    private static final int COMBO_WINDOW_TICKS = 40;
    private static final int LUNGE_COOLDOWN_TICKS = 20;
    private static final float SECOND_HIT_MULTIPLIER = 1.5F;
    private static final float SCYTHE_BONUS_DAMAGE = 7.0F;
    private final Map<Player, ComboState> combos = new WeakHashMap<>();
    private final Map<Player, Integer> lastLungeTicks = new WeakHashMap<>();

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity();

        // Frontal parry while right-click is held with the scythe.
        if (victim instanceof Player defender
                && defender.isUsingItem()
                && defender.getUseItem().is(ModItems.SCYTHE.get())
                && attacker != null
                && attacker != defender
                && isInFront(defender, attacker)) {
            event.setAmount(0.0F);
            damageScythe(defender, 1);
            defender.stopUsingItem();
            return;
        }

        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }

        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(ModItems.SCYTHE.get())) {
            combos.remove(player);
            return;
        }

        int now = player.tickCount;
        UUID targetId = victim.getUUID();
        ComboState previous = combos.get(player);
        boolean continuing = previous != null
                && previous.targetId.equals(targetId)
                && now - previous.lastHitTick <= COMBO_WINDOW_TICKS;
        int hitNumber = continuing ? previous.hitNumber + 1 : 1;
        combos.put(player, new ComboState(targetId, now, hitNumber));

        // Heavy base hit; every second consecutive hit is the empowered strike.
        event.setAmount(event.getAmount() + SCYTHE_BONUS_DAMAGE);
        if (hitNumber % 2 == 0) {
            event.setAmount(event.getAmount() * SECOND_HIT_MULTIPLIER);
        }

        // Airborne strike lunges in the look direction with a short cooldown.
        Integer lastLunge = lastLungeTicks.get(player);
        if (!player.onGround() && (lastLunge == null || now - lastLunge >= LUNGE_COOLDOWN_TICKS)) {
            player.setDeltaMovement(player.getLookAngle().scale(1.25D).add(0.0D, 0.18D, 0.0D));
            lastLungeTicks.put(player, now);
        }

        // Phantom Hand synergy: 25% lifesteal, +1 food and +50 scythe durability.
        if (player.getOffhandItem().is(ModItems.PHANTOM_HAND.get())) {
            float dealt = event.getAmount();
            if (dealt > 0.0F) {
                player.heal(dealt * 0.25F);
                player.getFoodData().eat(1, 0.0F);
                weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - 50));
            }
        }
    }

    private static boolean isInFront(Player defender, Entity attacker) {
        Vec3 toAttacker = attacker.position().subtract(defender.position());
        Vec3 look = defender.getLookAngle();
        Vec3 horizontalToAttacker = new Vec3(toAttacker.x, 0.0D, toAttacker.z);
        Vec3 horizontalLook = new Vec3(look.x, 0.0D, look.z);
        return horizontalToAttacker.lengthSqr() > 1.0E-6D
                && horizontalLook.lengthSqr() > 1.0E-6D
                && horizontalLook.normalize().dot(horizontalToAttacker.normalize()) > 0.0D;
    }

    private static void damageScythe(Player player, int amount) {
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.SCYTHE.get())) {
            return;
        }
        int nextDamage = stack.getDamageValue() + amount;
        if (nextDamage >= stack.getMaxDamage()) {
            stack.shrink(1);
            player.stopUsingItem();
        } else {
            stack.setDamageValue(nextDamage);
        }
    }

    private record ComboState(UUID targetId, int lastHitTick, int hitNumber) {}
}
