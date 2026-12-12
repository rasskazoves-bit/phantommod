package dev.rasskazoves.phantommod.combat;

import dev.rasskazoves.phantommod.registry.ModItems;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/** Scythe combat: combo strikes, frontal parry, shield disabling and airborne lunge. */
public final class ScytheCombatHandler {
    private static final int COMBO_WINDOW_TICKS = 40;
    private static final int LUNGE_COOLDOWN_TICKS = 20;
    private static final float SECOND_HIT_MULTIPLIER = 1.5F;
    private static final float SCYTHE_BONUS_DAMAGE = 7.0F;
    private final Map<Player, ComboState> combos = new WeakHashMap<>();
    private final Map<Player, Integer> lastLungeTicks = new WeakHashMap<>();


    /** The scythe occupies both hands: prevent offhand item/block interactions. */
    @SubscribeEvent
    public void onOffhandItemUse(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() == InteractionHand.OFF_HAND
                && event.getEntity().getMainHandItem().is(ModItems.SCYTHE.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onOffhandBlockUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() == InteractionHand.OFF_HAND
                && event.getEntity().getMainHandItem().is(ModItems.SCYTHE.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        Entity attacker = event.getSource().getEntity();
        LivingEntity victim = event.getEntity();

        // Disable a shield before vanilla's shield-block check.
        if (attacker instanceof Player player
                && player.getMainHandItem().is(ModItems.SCYTHE.get())) {
            victim.disableShield(true);
        }

        // Holding right-click parries frontal attacks.
        if (!(victim instanceof Player player)
                || !player.isUsingItem()
                || !player.getUseItem().is(ModItems.SCYTHE.get())) {
            return;
        }
        Entity source = event.getSource().getEntity();
        if (source == null || source == player) {
            return;
        }
        Vec3 toAttacker = source.position().subtract(player.position());
        Vec3 look = player.getLookAngle();
        Vec3 horizontalToAttacker = new Vec3(toAttacker.x, 0.0D, toAttacker.z);
        Vec3 horizontalLook = new Vec3(look.x, 0.0D, look.z);
        if (horizontalToAttacker.lengthSqr() > 1.0E-6D
                && horizontalLook.lengthSqr() > 1.0E-6D
                && horizontalLook.normalize().dot(horizontalToAttacker.normalize()) > 0.0D) {
            event.setCanceled(true);
            damageScythe(player, 1);
            player.getCooldowns().addCooldown(ModItems.SCYTHE.get(), 4);
        }
    }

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

        event.setAmount(event.getAmount() + SCYTHE_BONUS_DAMAGE);
        if (hitNumber % 2 == 0) {
            event.setAmount(event.getAmount() * SECOND_HIT_MULTIPLIER);
        }

        Integer lastLunge = lastLungeTicks.get(player);
        if (!player.onGround() && (lastLunge == null || now - lastLunge >= LUNGE_COOLDOWN_TICKS)) {
            player.setDeltaMovement(player.getLookAngle().scale(1.25D).add(0.0D, 0.18D, 0.0D));
            player.hasImpulse = true;
            lastLungeTicks.put(player, now);
        }

        if (!player.getOffhandItem().is(ModItems.PHANTOM_HAND.get())) {
            return;
        }
        float damageDealt = event.getAmount();
        if (damageDealt > 0.0F) {
            player.heal(damageDealt * 0.25F);
            player.getFoodData().eat(1, 0.0F);
            weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - 50));
        }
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
