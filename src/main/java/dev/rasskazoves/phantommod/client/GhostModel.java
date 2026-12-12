package dev.rasskazoves.phantommod.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class GhostModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("phantommod", "ghost"), "main"
    );

    public GhostModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -16.0F, 0.0F));

        root.addOrReplaceChild("robe",
                CubeListBuilder.create()
                        .texOffs(16, 16)
                        .addBox(-4.0F, -1.0F, -2.5F, 8.0F, 13.0F, 5.0F)
                        .texOffs(0, 32)
                        .addBox(-4.5F, 9.0F, -3.0F, 9.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, -15.0F, 0.0F));

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-1.5F, -1.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offset(5.5F, -14.0F, 0.0F));

        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(40, 16)
                        .mirror()
                        .addBox(-1.5F, -1.0F, -2.0F, 3.0F, 13.0F, 4.0F)
                        .mirror(false),
                PartPose.offset(-5.5F, -14.0F, 0.0F));

        root.addOrReplaceChild("shroud",
                CubeListBuilder.create()
                        .texOffs(32, 32)
                        .addBox(-4.0F, 0.0F, -2.5F, 8.0F, 8.0F, 5.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        // The Ghost's shroud hangs still; its motion is driven by the entity.
    }
}
