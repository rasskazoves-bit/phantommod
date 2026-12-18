package dev.rasskazoves.phantommod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ghost King boss: 100 HP, takes half damage and attacks with a pause-then-dash.
 * The Phantom Hand status effect is not registered in the mod yet; dash collision
 * damage is implemented here, with the status-effect hook left for that feature.
 */
public class GhostKingEntity extends Monster {
    private int dashCooldown;
    private int windupTicks;
    private int dashTicks;
    private Vec3 dashDirection = Vec3.ZERO;
    private final Set<UUID> hitDuringDash = new HashSet<>();

    public GhostKingEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();

        // The Ghost King always wears the complete Phantom armor set and carries
        // his unique sword. Guaranteed equipment drop chances preserve the set.
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PHANTOM_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.PHANTOM_CHESTPLATE.get()));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.PHANTOM_LEGGINGS.get()));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.PHANTOM_BOOTS.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GHOST_KING_SWORD.get()));

        this.setDropChance(EquipmentSlot.HEAD, 1.0F);
        this.setDropChance(EquipmentSlot.CHEST, 1.0F);
        this.setDropChance(EquipmentSlot.LEGS, 1.0F);
        this.setDropChance(EquipmentSlot.FEET, 1.0F);
        this.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }

        if (dashCooldown > 0) {
            dashCooldown--;
        }

        LivingEntity target = this.getTarget();
        if (windupTicks > 0) {
            this.setDeltaMovement(Vec3.ZERO);
            this.getNavigation().stop();
            windupTicks--;
            if (windupTicks == 0 && target != null && target.isAlive()) {
                Vec3 direction = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
                if (direction.lengthSqr() > 0.0001D) {
                    dashDirection = direction.normalize();
                    dashTicks = 12;
                    hitDuringDash.clear();
                } else {
                    dashCooldown = 40;
                }
            }
            return;
        }

        if (dashTicks > 0) {
            this.setDeltaMovement(dashDirection.scale(2.35D).add(0.0D, 0.04D, 0.0D));
            ServerLevel serverLevel = (ServerLevel) this.level();
            for (LivingEntity victim : this.level().getEntitiesOfClass(
                    LivingEntity.class, this.getBoundingBox().inflate(0.65D),
                    entity -> entity != this && entity.isAlive())) {
                if (hitDuringDash.add(victim.getUUID())) {
                    victim.hurtServer(serverLevel, this.damageSources().mobAttack(this), 10.0F);
                }
            }
            dashTicks--;
            if (dashTicks == 0) {
                this.setDeltaMovement(Vec3.ZERO);
                dashCooldown = 80;
            }
            return;
        }

        if (target != null && target.isAlive() && dashCooldown == 0
                && this.distanceToSqr(target) <= 24.0D * 24.0D) {
            windupTicks = 20;
            this.setDeltaMovement(Vec3.ZERO);
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return super.hurtServer(level, source, amount * 0.5F);
    }
}
