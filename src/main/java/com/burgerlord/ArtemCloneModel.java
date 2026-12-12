package com.burgerlord;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

/** Модель клона: при мигрени обе руки на голове, голова покачивается. */
public class ArtemCloneModel extends HumanoidModel<ArtemCloneRenderState> {
    public ArtemCloneModel(ModelPart root) {
        super(root);
    }

    public void setupAnim(ArtemCloneRenderState state) {
        super.setupAnim((HumanoidRenderState) state);
        if (state.headache) {
            float sway = Mth.sin((double) (state.ageInTicks * 0.25f)) * 0.08f;
            this.rightArm.xRot = -2.75f;
            this.leftArm.xRot = -2.75f;
            this.rightArm.yRot = -0.45f;
            this.leftArm.yRot = 0.45f;
            this.rightArm.zRot = 0.2f;
            this.leftArm.zRot = -0.2f;
            this.head.xRot = 0.35f;
            this.head.zRot = sway;
            this.hat.xRot = this.head.xRot;
            this.hat.zRot = this.head.zRot;
            this.rightLeg.xRot = 0.0f;
            this.leftLeg.xRot = 0.0f;
        }
    }
}
