/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.resources.Identifier
 */
package com.burgerlord;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public final class ModLayers {
    public static final ModelLayerLocation BURGER_LORD = new ModelLayerLocation(Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"burger_lord"), "main");
    public static final ModelLayerLocation TAXI = new ModelLayerLocation(Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"taxi"), "main");

    public static final ModelLayerLocation ARTEM_CLONE = new ModelLayerLocation(Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"artem_clone"), "main");

    private ModLayers() {
    }

    public static LayerDefinition burgerLord() {
        MeshDefinition mesh = HumanoidModel.createMesh((CubeDeformation)CubeDeformation.NONE, (float)0.0f);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0f, -11.0f, -4.0f, 8.0f, 3.0f, 8.0f, new CubeDeformation(0.3f)), PartPose.ZERO);
        head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(64, 16).addBox(-5.0f, -14.0f, -1.0f, 2.0f, 6.0f, 2.0f), PartPose.ZERO);
        head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(72, 16).addBox(3.0f, -14.0f, -1.0f, 2.0f, 6.0f, 2.0f), PartPose.ZERO);
        head.addOrReplaceChild("big_bun", CubeListBuilder.create().texOffs(64, 28).addBox(-5.0f, -13.0f, -5.0f, 10.0f, 6.0f, 10.0f), PartPose.ZERO);
        body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(64, 48).addBox(-4.0f, 0.0f, 2.0f, 8.0f, 14.0f, 1.0f), PartPose.ZERO);
        for (int i = 0; i < 3; ++i) {
            body.addOrReplaceChild("spike" + i, CubeListBuilder.create().texOffs(84, 48).addBox(-1.0f, 1.0f + (float)i * 4.0f, 2.0f, 2.0f, 3.0f, 3.0f), PartPose.ZERO);
        }
        rightArm.addOrReplaceChild("pad_r", CubeListBuilder.create().texOffs(64, 64).addBox(-4.0f, -3.5f, -3.0f, 6.0f, 3.0f, 6.0f), PartPose.ZERO);
        leftArm.addOrReplaceChild("pad_l", CubeListBuilder.create().texOffs(64, 64).addBox(-2.0f, -3.5f, -3.0f, 6.0f, 3.0f, 6.0f), PartPose.ZERO);
        body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(64, 76).addBox(-11.0f, 0.0f, 0.0f, 10.0f, 1.0f, 8.0f), PartPose.offsetAndRotation((float)-2.0f, (float)2.0f, (float)3.0f, (float)0.5f, (float)0.0f, (float)0.6f));
        body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(64, 76).addBox(1.0f, 0.0f, 0.0f, 10.0f, 1.0f, 8.0f), PartPose.offsetAndRotation((float)2.0f, (float)2.0f, (float)3.0f, (float)0.5f, (float)0.0f, (float)-0.6f));
        body.addOrReplaceChild("backpack", CubeListBuilder.create().texOffs(100, 64).addBox(-4.0f, 1.0f, 2.0f, 8.0f, 9.0f, 5.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_deck", CubeListBuilder.create().texOffs(64, 88).addBox(-3.0f, 24.0f, -7.0f, 6.0f, 2.0f, 14.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_stem", CubeListBuilder.create().texOffs(88, 104).addBox(-0.5f, 10.0f, -9.0f, 1.0f, 14.0f, 1.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_bar", CubeListBuilder.create().texOffs(64, 104).addBox(-4.0f, 9.0f, -9.0f, 8.0f, 1.0f, 1.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_wheel_f", CubeListBuilder.create().texOffs(96, 104).addBox(-1.0f, 24.0f, -11.0f, 2.0f, 4.0f, 4.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_wheel_b", CubeListBuilder.create().texOffs(96, 104).addBox(-1.0f, 24.0f, 7.0f, 2.0f, 4.0f, 4.0f), PartPose.ZERO);
        root.addOrReplaceChild("scooter_battery", CubeListBuilder.create().texOffs(64, 112).addBox(-1.5f, 22.0f, -2.0f, 3.0f, 2.0f, 5.0f), PartPose.ZERO);
        return LayerDefinition.create((MeshDefinition)mesh, (int)128, (int)128);
    }

    public static LayerDefinition artemClone() {
        MeshDefinition mesh = HumanoidModel.createMesh((CubeDeformation)CubeDeformation.NONE, (float)0.0f);
        return LayerDefinition.create((MeshDefinition)mesh, (int)64, (int)64);
    }

    public static LayerDefinition taxi() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartPose base = PartPose.offset((float)0.0f, (float)24.0f, (float)0.0f);
        root.addOrReplaceChild("chassis", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0f, -11.0f, -28.0f, 28.0f, 8.0f, 56.0f), base);
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, 64).addBox(-13.0f, -25.0f, -6.0f, 26.0f, 2.0f, 24.0f), base);
        root.addOrReplaceChild("sign", CubeListBuilder.create().texOffs(170, 64).addBox(-4.0f, -28.0f, 2.0f, 8.0f, 3.0f, 4.0f), base);
        for (int sx : new int[]{-1, 1}) {
            for (int z : new int[]{-6, 16}) {
                root.addOrReplaceChild("pillar_" + sx + "_" + z, CubeListBuilder.create().texOffs(112, 64).addBox((float)sx * 12.0f - 1.0f, -23.0f, (float)z, 2.0f, 12.0f, 2.0f), base);
            }
        }
        root.addOrReplaceChild("driver_body", CubeListBuilder.create().texOffs(28, 96).addBox(-11.0f, -21.0f, -2.0f, 8.0f, 10.0f, 4.0f), base);
        root.addOrReplaceChild("driver_head", CubeListBuilder.create().texOffs(0, 96).addBox(-10.0f, -27.0f, -3.0f, 6.0f, 6.0f, 6.0f), base);
        root.addOrReplaceChild("seat_driver", CubeListBuilder.create().texOffs(56, 96).addBox(-12.0f, -15.0f, 1.0f, 10.0f, 4.0f, 8.0f), base);
        root.addOrReplaceChild("seat_pass", CubeListBuilder.create().texOffs(56, 96).addBox(2.0f, -15.0f, 8.0f, 10.0f, 4.0f, 8.0f), base);
        root.addOrReplaceChild("wheel_fl", CubeListBuilder.create().texOffs(130, 64).addBox(-2.0f, -4.0f, -4.0f, 4.0f, 8.0f, 8.0f), PartPose.offset((float)-15.0f, (float)20.0f, (float)-18.0f));
        root.addOrReplaceChild("wheel_fr", CubeListBuilder.create().texOffs(130, 64).addBox(-2.0f, -4.0f, -4.0f, 4.0f, 8.0f, 8.0f), PartPose.offset((float)15.0f, (float)20.0f, (float)-18.0f));
        root.addOrReplaceChild("wheel_bl", CubeListBuilder.create().texOffs(130, 64).addBox(-2.0f, -4.0f, -4.0f, 4.0f, 8.0f, 8.0f), PartPose.offset((float)-15.0f, (float)20.0f, (float)18.0f));
        root.addOrReplaceChild("wheel_br", CubeListBuilder.create().texOffs(130, 64).addBox(-2.0f, -4.0f, -4.0f, 4.0f, 8.0f, 8.0f), PartPose.offset((float)15.0f, (float)20.0f, (float)18.0f));
        return LayerDefinition.create((MeshDefinition)mesh, (int)256, (int)128);
    }
}

