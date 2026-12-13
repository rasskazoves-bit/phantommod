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
    private final ModelPart head;
    private final ModelPart robe;
    private final ModelPart leftArm;
    private final ModelPart rightArm;

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("phantommod", "ghost"), "main"
    );

    public GhostModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.robe = root.getChild("robe");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -16.0F, 0.0F));

        // Cold, luminous eyes set deep into the spectral face.
        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(0, 58)
                        .addBox(-2.5F, -4.5F, -4.15F, 1.5F, 1.0F, 0.35F),
                PartPose.ZERO);
        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(0, 58)
                        .addBox(1.0F, -4.5F, -4.15F, 1.5F, 1.0F, 0.35F),
                PartPose.ZERO);

        // Tall, spiked crown matching the Ghost's spectral royal silhouette.
        head.addOrReplaceChild("crown_band",
                CubeListBuilder.create()
                        .texOffs(0, 48)
                        .addBox(-4.5F, -9.5F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("crown_front_spike",
                CubeListBuilder.create()
                        .texOffs(38, 48)
                        .addBox(-0.75F, -14.0F, -4.0F, 1.5F, 5.0F, 1.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("crown_left_spike",
                CubeListBuilder.create()
                        .texOffs(44, 48)
                        .addBox(-4.0F, -12.0F, -0.75F, 1.5F, 4.0F, 1.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("crown_right_spike",
                CubeListBuilder.create()
                        .texOffs(50, 48)
                        .addBox(2.5F, -12.0F, -0.75F, 1.5F, 4.0F, 1.5F),
                PartPose.ZERO);
        head.addOrReplaceChild("crown_rear_spike",
                CubeListBuilder.create()
                        .texOffs(56, 48)
                        .addBox(-0.75F, -12.0F, 2.5F, 1.5F, 4.0F, 1.5F),
                PartPose.ZERO);

        PartDefinition robe = root.addOrReplaceChild("robe",
                CubeListBuilder.create()
                        .texOffs(16, 16)
                        .addBox(-4.0F, -1.0F, -2.5F, 8.0F, 13.0F, 5.0F)
                        .texOffs(0, 32)
                        .addBox(-4.5F, 9.0F, -3.0F, 9.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, -15.0F, 0.0F));

        // Dark ceremonial breastplate and a raised collar over the blue shroud.
        robe.addOrReplaceChild("breastplate",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.5F, 0.0F, -3.05F, 7.0F, 5.0F, 0.7F),
                PartPose.ZERO);
        robe.addOrReplaceChild("collar",
                CubeListBuilder.create().texOffs(48, 0)
                        .addBox(-3.5F, -1.5F, -3.0F, 7.0F, 2.0F, 1.0F),
                PartPose.ZERO);

        // Two chains cross the chest and hang down from the shoulders.
        robe.addOrReplaceChild("chain_left_upper",
                CubeListBuilder.create().texOffs(0, 60)
                        .addBox(-3.0F, 1.0F, -3.35F, 1.0F, 1.0F, 0.35F),
                PartPose.ZERO);
        robe.addOrReplaceChild("chain_left_lower",
                CubeListBuilder.create().texOffs(0, 60)
                        .addBox(-2.5F, 2.0F, -3.35F, 1.0F, 1.0F, 0.35F),
                PartPose.ZERO);
        robe.addOrReplaceChild("chain_center",
                CubeListBuilder.create().texOffs(0, 60)
                        .addBox(-0.5F, 3.0F, -3.4F, 1.0F, 1.0F, 0.35F),
                PartPose.ZERO);
        robe.addOrReplaceChild("chain_right_upper",
                CubeListBuilder.create().texOffs(0, 60)
                        .addBox(1.5F, 2.0F, -3.35F, 1.0F, 1.0F, 0.35F),
                PartPose.ZERO);
        robe.addOrReplaceChild("chain_right_lower",
                CubeListBuilder.create().texOffs(0, 60)
                        .addBox(2.0F, 3.0F, -3.35F, 1.0F, 1.0F, 0.35F),
                PartPose.ZERO);

        // Torn robe tails give the lower silhouette a ragged, floating outline.
        robe.addOrReplaceChild("robe_tail_left",
                CubeListBuilder.create().texOffs(16, 48)
                        .addBox(-4.0F, 12.0F, -2.4F, 2.5F, 5.0F, 4.8F),
                PartPose.ZERO);
        robe.addOrReplaceChild("robe_tail_center",
                CubeListBuilder.create().texOffs(30, 48)
                        .addBox(-1.25F, 12.0F, -2.4F, 2.5F, 6.0F, 4.8F),
                PartPose.ZERO);
        robe.addOrReplaceChild("robe_tail_right",
                CubeListBuilder.create().texOffs(44, 48)
                        .addBox(1.5F, 12.0F, -2.4F, 2.5F, 4.0F, 4.8F),
                PartPose.ZERO);

        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(40, 16)
                        .addBox(-1.5F, -1.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offset(5.5F, -14.0F, 0.0F));

        root.addOrReplaceChild("left_pauldron",
                CubeListBuilder.create().texOffs(48, 8)
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 2.5F, 5.0F),
                PartPose.offset(5.5F, -14.0F, 0.0F));

        root.addOrReplaceChild("right_pauldron",
                CubeListBuilder.create().texOffs(48, 8).mirror()
                        .addBox(-2.5F, -1.0F, -2.5F, 5.0F, 2.5F, 5.0F).mirror(false),
                PartPose.offset(-5.5F, -14.0F, 0.0F));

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
        // A slow spectral hover and restrained arm sway keep the silhouette alive.
        float idle = state.ageInTicks * 0.045F;
        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);
        this.robe.y = -15.0F + (float) Math.sin(idle) * 0.35F;
        this.leftArm.xRot = (float) Math.cos(idle) * 0.08F;
        this.rightArm.xRot = -(float) Math.cos(idle) * 0.08F;
    }
}
