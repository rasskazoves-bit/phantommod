package dev.rasskazoves.phantommod.combat;

import dev.rasskazoves.phantommod.entity.GhostKingEntity;
import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Passive defenses granted by wearing a complete Phantom or Sand armor set.
 * Active set abilities are implemented separately so partial sets never grant
 * any of these bonuses.
 */
public final class ArmorSetHandler {
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity wearer = event.getEntity();

        if (wearer instanceof GhostKingEntity || hasFullPhantomSet(wearer) || hasFullSandSet(wearer)) {
            event.setAmount(event.getAmount() * 0.5F);
        }
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity wearer = event.getEntity();
        if (!wearer.level().isClientSide() && hasFullPhantomSet(wearer)) {
            // Refresh frequently; this keeps the set bonus active without
            // permanently modifying the entity's saved potion effects.
            if (wearer.tickCount % 40 == 0) {
                wearer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false));
            }
        }
    }

    @SubscribeEvent
    public void onLivingKnockBack(LivingKnockBackEvent event) {
        if (hasFullSandSet(event.getEntity())) {
            event.setStrength(0.0F);
        }
    }

    public static boolean hasFullPhantomSet(LivingEntity entity) {
        return isWearing(entity, EquipmentSlot.HEAD, ModItems.PHANTOM_HELMET.get())
                && isWearing(entity, EquipmentSlot.CHEST, ModItems.PHANTOM_CHESTPLATE.get())
                && isWearing(entity, EquipmentSlot.LEGS, ModItems.PHANTOM_LEGGINGS.get())
                && isWearing(entity, EquipmentSlot.FEET, ModItems.PHANTOM_BOOTS.get());
    }

    public static boolean hasFullSandSet(LivingEntity entity) {
        return isWearing(entity, EquipmentSlot.HEAD, ModItems.SAND_HELMET.get())
                && isWearing(entity, EquipmentSlot.CHEST, ModItems.SAND_CHESTPLATE.get())
                && isWearing(entity, EquipmentSlot.LEGS, ModItems.SAND_LEGGINGS.get())
                && isWearing(entity, EquipmentSlot.FEET, ModItems.SAND_BOOTS.get());
    }

    private static boolean isWearing(LivingEntity entity, EquipmentSlot slot,
                                     net.minecraft.world.item.Item item) {
        ItemStack stack = entity.getItemBySlot(slot);
        return stack.is(item);
    }
}
