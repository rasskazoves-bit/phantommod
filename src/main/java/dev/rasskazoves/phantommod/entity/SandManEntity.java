package dev.rasskazoves.phantommod.entity;

import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Sand Man boss with 30 HP, the complete Sand armor set, and Sand Man Hand.
 * Its only combat behavior is ordinary melee using its equipped hand.
 */
public class SandManEntity extends Monster {
    public SandManEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SAND_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.SAND_CHESTPLATE.get()));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.SAND_LEGGINGS.get()));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.SAND_BOOTS.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SAND_MAN_HAND.get()));
        this.setDropChance(EquipmentSlot.HEAD, 1.0F);
        this.setDropChance(EquipmentSlot.CHEST, 1.0F);
        this.setDropChance(EquipmentSlot.LEGS, 1.0F);
        this.setDropChance(EquipmentSlot.FEET, 1.0F);
        // The Sand Man Hand is part of the boss's kit, not an additional guaranteed drop.
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    /**
     * The Sand Man's equipped Sand Man Hand launches a victim on a successful
     * melee hit. The impulse is intentionally strong: a high vertical launch
     * and a forward shove, rather than ordinary vanilla knockback.
     */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof net.minecraft.world.entity.LivingEntity livingTarget) {
            Vec3 forward = livingTarget.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (forward.lengthSqr() < 1.0E-6D) {
                forward = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            }
            forward = forward.normalize();
            // Calibrated for roughly five horizontal blocks and a ten-block
            // vertical apex under normal airborne drag and gravity. Actual travel
            // remains subject to collisions and the target's movement effects.
            livingTarget.setDeltaMovement(forward.x * 0.46D, 1.27D, forward.z * 0.46D);
            // Ensure the server sends the new velocity to the client immediately.
            livingTarget.hurtMarked = true;
        }
        return hit;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }
}