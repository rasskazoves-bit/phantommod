package dev.rasskazoves.phantommod.client;

import dev.rasskazoves.phantommod.PhantomMod;
import dev.rasskazoves.phantommod.entity.GhostEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class GhostRenderer extends MobRenderer<GhostEntity, LivingEntityRenderState, GhostModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(PhantomMod.MOD_ID, "textures/entity/ghost.png");

    public GhostRenderer(EntityRendererProvider.Context context) {
        super(context, new GhostModel(context.bakeLayer(GhostModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
