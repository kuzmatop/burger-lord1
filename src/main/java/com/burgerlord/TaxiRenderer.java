package com.burgerlord;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class TaxiRenderer extends MobRenderer<TaxiEntity, LivingEntityRenderState, TaxiModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "textures/entity/taxi.png");

    public TaxiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new TaxiModel(ctx.bakeLayer(ModLayers.TAXI)), 1.0f);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
