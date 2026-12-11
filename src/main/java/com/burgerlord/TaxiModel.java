package com.burgerlord;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class TaxiModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart[] wheels;

    public TaxiModel(ModelPart root) {
        super(root);
        this.wheels = new ModelPart[]{root.getChild("wheel_fl"), root.getChild("wheel_fr"),
                root.getChild("wheel_bl"), root.getChild("wheel_br")};
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float rot = state.walkAnimationPos * 1.2f;
        for (ModelPart w : wheels) w.xRot = rot;
    }
}
