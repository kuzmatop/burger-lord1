package com.burgerlord;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

/** Курьер Ветерок на электросамокате. */
public class CourierRenderer extends HumanoidMobRenderer<CourierEntity, BurgerLordRenderState, BurgerLordModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/courier.png");

    public CourierRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BurgerLordModel(ctx.bakeLayer(ModLayers.BURGER_LORD)), 0.4f);
    }

    @Override
    public BurgerLordRenderState createRenderState() {
        return new BurgerLordRenderState();
    }

    @Override
    public void extractRenderState(CourierEntity entity, BurgerLordRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = 1;
        state.stage = 1;
        state.aggressive = false;
    }

    @Override
    public Identifier getTextureLocation(BurgerLordRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(BurgerLordRenderState state, PoseStack poseStack) {
        // поднимаем на высоту доски самоката (2 пикселя)
        poseStack.translate(0.0f, 0.125f, 0.0f);
    }
}
