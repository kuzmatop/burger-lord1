package com.burgerlord;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Гуманоидная модель; в бою руки подняты вперёд, как у зомби, с лёгким покачиванием. */
public class BurgerLordModel extends HumanoidModel<BurgerLordRenderState> {
    public BurgerLordModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(BurgerLordRenderState state) {
        super.setupAnim(state);
        if (state.aggressive) {
            float bob = Mth.sin(state.ageInTicks * 0.1f) * 0.05f;
            this.rightArm.xRot = -1.45f + bob;
            this.leftArm.xRot = -1.45f - bob;
            this.rightArm.yRot = -0.1f;
            this.leftArm.yRot = 0.1f;
        }
    }
}
