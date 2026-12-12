package com.burgerlord;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class ArtemCloneRenderer extends HumanoidMobRenderer<ArtemCloneEntity, ArtemCloneRenderState, ArtemCloneModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath((String) "burgerlord", (String) "textures/entity/artem_clone.png");

    public ArtemCloneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, (HumanoidModel) new ArtemCloneModel(ctx.bakeLayer(ModLayers.ARTEM_CLONE)), 0.5f);
    }

    public ArtemCloneRenderState createRenderState() {
        return new ArtemCloneRenderState();
    }

    public void extractRenderState(ArtemCloneEntity entity, ArtemCloneRenderState state, float partialTick) {
        super.extractRenderState((Mob) entity, (HumanoidRenderState) state, partialTick);
        state.headache = entity.isHeadache();
    }

    public Identifier getTextureLocation(ArtemCloneRenderState state) {
        return TEXTURE;
    }
}
