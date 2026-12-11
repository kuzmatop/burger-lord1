package com.burgerlord;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class BurgerLordRenderState extends HumanoidRenderState {
    public int stage = 1;
    public boolean aggressive = false;
    /** 0 = Артемка/котлетка, 1 = курьер на самокате. */
    public int variant = 0;
}
