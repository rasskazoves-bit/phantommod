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
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Scythe combat and Phantom Hand weapon synergy.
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
        if (weapon.is(ModItems.SCYTHE.get())) {
            int now = player.tickCount;
            UUID targetId = victim.getUUID();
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
            if (!player.onGround()
                    && (lastLunge == null || now - lastLunge >= LUNGE_COOLDOWN_TICKS)) {
                player.setDeltaMovement(player.getLookAngle().scale(1.25D).add(0.0D, 0.18D, 0.0D));
                lastLungeTicks.put(player, now);
            }
        } else {
            combos.remove(player);
        }

        // Phantom Hand empowers Phantom weapons: heal for 25% of final hit
        // damage, restore one food point and repair 50 durability.
        if (weapon.is(ModItems.SCYTHE.get()) || weapon.is(ModItems.PHANTOM_SWORD.get())) {
            if (player.getOffhandItem().is(ModItems.PHANTOM_HAND.get())) {
                float dealt = event.getAmount();
                if (dealt > 0.0F) {
                    player.heal(dealt * 0.25F);
                    player.getFoodData().eat(1, 0.0F);
                    if (weapon.isDamageableItem()) {
                        weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - 50));
                    }
                }
            }
        }

        // Sand Hand gives melee hits a forceful outward knockback.
        if (player.getOffhandItem().is(ModItems.SAND_MAN_HAND.get())
                && !victim.isRemoved() && victim.isAlive()) {
            double dx = victim.getX() - player.getX();
            double dz = victim.getZ() - player.getZ();
            if (dx * dx + dz * dz > 1.0E-6D) {
                // Push away from the wielder and launch the target high.
                // Normalize the horizontal direction so diagonal hits have
                // the same forward strength.
                double horizontalLength = Math.sqrt(dx * dx + dz * dz);
                Vec3 launch = new Vec3(dx / horizontalLength, 0.0D, dz / horizontalLength)
                        .scale(0.85D)
                        .add(0.0D, 1.35D, 0.0D);
                victim.setDeltaMovement(victim.getDeltaMovement().add(launch));
                victim.hurtMarked = true;
            }
        }
    }

    // EventBus 7 cancellation predicates: true cancels the offhand interaction.
    @SubscribeEvent
    public boolean onOffhandItemUse(PlayerInteractEvent.RightClickItem event) {
        return event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND
                && event.getEntity().getMainHandItem().is(ModItems.SCYTHE.get());
    }

    @SubscribeEvent
    public boolean onOffhandBlockUse(PlayerInteractEvent.RightClickBlock event) {
        return event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND
                && event.getEntity().getMainHandItem().is(ModItems.SCYTHE.get());
    }

    @SubscribeEvent
    public boolean onOffhandEntityUse(PlayerInteractEvent.EntityInteract event) {
        return event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND
                && event.getEntity().getMainHandItem().is(ModItems.SCYTHE.get());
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
