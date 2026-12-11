package com.burgerlord;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

public class BurgerMinionRenderer extends HumanoidMobRenderer<BurgerMinionEntity, BurgerLordRenderState, BurgerLordModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/burger_minion.png");

    public BurgerMinionRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BurgerLordModel(ctx.bakeLayer(ModLayers.BURGER_LORD)), 0.4f);
    }

    @Override
    public BurgerLordRenderState createRenderState() {
        return new BurgerLordRenderState();
    }

    @Override
    public void extractRenderState(BurgerMinionEntity entity, BurgerLordRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.stage = 1;
        state.variant = 2; // ничего лишнего не показывать
    }

    @Override
    public Identifier getTextureLocation(BurgerLordRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(BurgerLordRenderState state, PoseStack poseStack) {
        poseStack.scale(0.75f, 0.75f, 0.75f);
    }
}
