package dev.rasskazoves.phantommod.registry;

import dev.rasskazoves.phantommod.PhantomMod;
import dev.rasskazoves.phantommod.entity.GhostEntity;
import dev.rasskazoves.phantommod.entity.GhostKingEntity;
import dev.rasskazoves.phantommod.entity.SandManEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, PhantomMod.MOD_ID);

    public static final RegistryObject<EntityType<GhostEntity>> GHOST = ENTITY_TYPES.register(
            "ghost",
            () -> EntityType.Builder.of(GhostEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(PhantomMod.MOD_ID, "ghost")))
    );

    public static final RegistryObject<EntityType<GhostKingEntity>> GHOST_KING = ENTITY_TYPES.register(
            "ghost_king",
            () -> EntityType.Builder.of(GhostKingEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.9F).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(PhantomMod.MOD_ID, "ghost_king")))
    );

    public static final RegistryObject<EntityType<SandManEntity>> SAND_MAN = ENTITY_TYPES.register(
            "sand_man",
            () -> EntityType.Builder.of(SandManEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.4F).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(PhantomMod.MOD_ID, "sand_man")))
    );

    private ModEntities() {}

    @Mod.EventBusSubscriber(modid = PhantomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Attributes {
        private Attributes() {}

        @SubscribeEvent
        public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(GHOST.get(), GhostEntity.createAttributes().build());
            event.put(GHOST_KING.get(), GhostKingEntity.createAttributes().build());
            event.put(SAND_MAN.get(), SandManEntity.createAttributes().build());
        }
    }
}