package com.burgerlord;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Гуманоидная модель с дополнительными частями: корона (3), рога (4), гигантская булка (5), плащ (3-5),
 * шипы (4-5), наплечники (2-5), крылья (5). Для курьера включаются рюкзак и самокат.
 */
public class BurgerLordModel extends HumanoidModel<BurgerLordRenderState> {
    private final ModelPart crown, hornR, hornL, bigBun, cape, padR, padL, wingR, wingL, backpack;
    private final ModelPart[] spikes = new ModelPart[3];
    private final ModelPart[] scooter;

    public BurgerLordModel(ModelPart root) {
        super(root);
        this.crown = head.getChild("crown");
        this.hornR = head.getChild("horn_r");
        this.hornL = head.getChild("horn_l");
        this.bigBun = head.getChild("big_bun");
        this.cape = body.getChild("cape");
        for (int i = 0; i < 3; i++) this.spikes[i] = body.getChild("spike" + i);
        this.padR = rightArm.getChild("pad_r");
        this.padL = leftArm.getChild("pad_l");
        this.wingR = body.getChild("wing_r");
        this.wingL = body.getChild("wing_l");
        this.backpack = body.getChild("backpack");
        this.scooter = new ModelPart[]{root.getChild("scooter_deck"), root.getChild("scooter_stem"),
                root.getChild("scooter_bar"), root.getChild("scooter_wheel_f"), root.getChild("scooter_wheel_b"),
                root.getChild("scooter_battery")};
    }

    @Override
    public void setupAnim(BurgerLordRenderState state) {
        super.setupAnim(state);
        boolean courier = state.variant == 1;
        boolean boss = !courier && state.variant == 0;
        int st = state.stage;

        crown.visible = boss && st == 3;
        hornR.visible = hornL.visible = boss && st == 4;
        bigBun.visible = boss && st >= 5;
        cape.visible = boss && st >= 3;
        for (ModelPart s : spikes) s.visible = boss && st >= 4;
        padR.visible = padL.visible = boss && st >= 2;
        wingR.visible = wingL.visible = boss && st >= 5;
        backpack.visible = courier;
        for (ModelPart s : scooter) s.visible = courier;
        this.hat.visible = !(boss && st >= 3);

        if (courier) {
            // стоит на самокате: ноги прямо, руки на руле
            this.rightLeg.xRot = 0.0f;
            this.leftLeg.xRot = 0.0f;
            this.rightArm.xRot = -1.2f;
            this.leftArm.xRot = -1.2f;
            this.rightArm.yRot = -0.1f;
            this.leftArm.yRot = 0.1f;
        } else if (state.aggressive) {
            float bob = Mth.sin(state.ageInTicks * 0.1f) * 0.05f;
            this.rightArm.xRot = -1.45f + bob;
            this.leftArm.xRot = -1.45f - bob;
            this.rightArm.yRot = -0.1f;
            this.leftArm.yRot = 0.1f;
        }
        if (boss && st >= 5) {
            float flap = Mth.sin(state.ageInTicks * 0.2f) * 0.15f;
            wingR.zRot = 0.6f + flap;
            wingL.zRot = -0.6f - flap;
        }
    }
}
