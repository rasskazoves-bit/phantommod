package dev.rasskazoves.phantommod.entity;

import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Ordinary Ghost mob. Rendering and shrieker replacement are registered separately.
 */
public class GhostEntity extends Monster {
    public GhostEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
        // Only equipment actually carried by this Ghost is eligible to drop.
        this.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 1.0F);
        this.setDropChance(EquipmentSlot.HEAD, 1.0F);
        this.setDropChance(EquipmentSlot.CHEST, 1.0F);
        this.setDropChance(EquipmentSlot.LEGS, 1.0F);
        this.setDropChance(EquipmentSlot.FEET, 1.0F);

        // A Ghost may spawn with zero to three Phantom armor pieces, never a full set.
        int armorPieces = this.random.nextInt(4);
        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        Item[] armorItems = {
                ModItems.PHANTOM_HELMET.get(), ModItems.PHANTOM_CHESTPLATE.get(),
                ModItems.PHANTOM_LEGGINGS.get(), ModItems.PHANTOM_BOOTS.get()
        };
        for (int i = 0; i < armorPieces; i++) {
            int selected = i + this.random.nextInt(armorSlots.length - i);
            EquipmentSlot slot = armorSlots[selected];
            armorSlots[selected] = armorSlots[i];
            armorSlots[i] = slot;
            Item armorItem = armorItems[selected];
            armorItems[selected] = armorItems[i];
            armorItems[i] = armorItem;
            this.setItemSlot(slot, new ItemStack(armorItem));
        }

        // Scythe and Phantom sword are distinct possible held weapons.
        if (this.random.nextInt(5) == 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SCYTHE.get()));
        } else if (this.random.nextInt(5) == 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.PHANTOM_SWORD.get()));
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            // When a target is hidden by terrain, the Ghost phases and flies directly
            // toward it instead of routing around walls.
            LivingEntity target = this.getTarget();
            boolean phasing = target != null && target.isAlive() && !this.hasLineOfSight(target);
            this.noPhysics = phasing;
            this.setNoGravity(phasing);
            if (phasing) {
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(
                        target.getX(), target.getY(), target.getZ(), 1.0D
                );
            }
        }
        long timeOfDay = Math.floorMod(this.level().getDayTime(), 24000L);
        boolean daytime = timeOfDay < 12000L;
        if (!this.level().isClientSide()
                && daytime
                && this.level().canSeeSky(this.blockPosition())
                && !this.level().isRainingAt(this.blockPosition())
                && !this.isInWater()) {
            this.setRemainingFireTicks(Math.max(this.getRemainingFireTicks(), 160));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return super.hurtServer(level, source, amount * 0.5F);
    }
}
