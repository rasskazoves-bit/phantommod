package dev.rasskazoves.phantommod.entity;

import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ghost King boss: 100 HP, with a pause-then-dash attack.
 * Dash collision damage is implemented here; the Phantom Hand status effect
 * is not registered yet and remains a separate feature.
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

        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PHANTOM_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.PHANTOM_CHESTPLATE.get()));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.PHANTOM_LEGGINGS.get()));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.PHANTOM_BOOTS.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.GHOST_KING_SWORD.get()));

        // The entity loot table is the single source of boss rewards. Explicitly
        // disable equipment drops so vanilla's default chances cannot duplicate them.
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.setDropChance(EquipmentSlot.LEGS, 0.0F);
        this.setDropChance(EquipmentSlot.FEET, 0.0F);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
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
            Vec3 dashVelocity = dashDirection.scale(2.35D).add(0.0D, 0.04D, 0.0D);
            this.setDeltaMovement(dashVelocity);
            ServerLevel serverLevel = (ServerLevel) this.level();

            // Sweep the hitbox along this tick's dash displacement so fast movement
            // cannot skip targets located between the King's current and next position.
            for (LivingEntity victim : this.level().getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().expandTowards(dashVelocity).inflate(0.65D),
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
}
