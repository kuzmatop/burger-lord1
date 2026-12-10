package com.burgerlord;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

public class BurgerLordRenderer extends HumanoidMobRenderer<BurgerLordEntity, BurgerLordRenderState, BurgerLordModel> {
    private static final Identifier STAGE1 = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/burger_lord_stage1.png");
    private static final Identifier STAGE2 = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/burger_lord_stage2.png");

    public BurgerLordRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BurgerLordModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.8f);
    }

    @Override
    public BurgerLordRenderState createRenderState() {
        return new BurgerLordRenderState();
    }

    @Override
    public void extractRenderState(BurgerLordEntity entity, BurgerLordRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.stage = entity.getStage();
        state.aggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(BurgerLordRenderState state) {
        return state.stage >= 2 ? STAGE2 : STAGE1;
    }

    @Override
    protected void scale(BurgerLordRenderState state, PoseStack poseStack) {
        float s = state.stage >= 2 ? 1.35f : 1.25f;
        poseStack.scale(s, s, s);
    }
}
