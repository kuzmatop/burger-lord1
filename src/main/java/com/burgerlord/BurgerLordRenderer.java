package com.burgerlord;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

/** Рендерер Артемки: 5 отдельных текстур по стадиям, размер растёт. */
public class BurgerLordRenderer extends HumanoidMobRenderer<BurgerLordEntity, BurgerLordRenderState, BurgerLordModel> {
    private static final Identifier[] TEXTURES = new Identifier[5];
    static {
        for (int i = 0; i < 5; i++) {
            TEXTURES[i] = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/burger_lord_stage" + (i + 1) + ".png");
        }
    }

    public BurgerLordRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BurgerLordModel(ctx.bakeLayer(ModLayers.BURGER_LORD)), 0.8f);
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
        state.variant = 0;
    }

    @Override
    public Identifier getTextureLocation(BurgerLordRenderState state) {
        return TEXTURES[Math.max(0, Math.min(4, state.stage - 1))];
    }

    @Override
    protected void scale(BurgerLordRenderState state, PoseStack poseStack) {
        float s = BossConstants.STAGE_SCALE[Math.max(0, Math.min(4, state.stage - 1))];
        poseStack.scale(s, s, s);
    }
}
