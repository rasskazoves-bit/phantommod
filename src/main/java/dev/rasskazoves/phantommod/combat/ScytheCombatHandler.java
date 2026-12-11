package dev.rasskazoves.phantommod.combat;

import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Prototype for the Phantom Hand + scythe lifesteal interaction.
 *
 * Until the crafting-table weapon imprint is implemented, holding the Phantom
 * Hand in the offhand activates the scythe's dedicated lifesteal effect.
 */
public final class ScytheCombatHandler {
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }

        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(ModItems.SCYTHE.get())
                || !player.getOffhandItem().is(ModItems.PHANTOM_HAND.get())) {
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
}
