package ru.bankmod;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Mob;

public final class NpcModel<T extends Mob> extends HumanoidModel<T> {
    public NpcModel(ModelPart root) {
        super(root);
    }

    /** Банкир: объёмный галстук, бейдж и очки. */
    public static LayerDefinition banker() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        root.getChild("body").addOrReplaceChild("tie",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1F, 0F, -3F, 2F, 8F, 1F), PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("badge",
                CubeListBuilder.create().texOffs(8, 32).addBox(1.5F, 2F, -2.5F, 2F, 2F, 1F), PartPose.ZERO);
        root.getChild("head").addOrReplaceChild("glasses",
                CubeListBuilder.create().texOffs(0, 48).addBox(-4F, -5F, -5F, 8F, 2F, 1F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Коллектор: шляпа с полями и портфель. */
    public static LayerDefinition collector() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        head.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 32).addBox(-5F, -8F, -5F, 10F, 1F, 10F), PartPose.ZERO);
        head.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(0, 44).addBox(-4F, -11F, -4F, 8F, 3F, 8F), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("case",
                CubeListBuilder.create().texOffs(40, 32).addBox(0F, 9F, -3F, 2F, 5F, 6F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
