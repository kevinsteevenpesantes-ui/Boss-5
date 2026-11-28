package com.example.bossmod.client.render;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;

public class SombraVorazRenderState extends LivingEntityRenderState {
    public int phase = 1;
    public int animState = 0;
    public int animTicks = 0;
    public boolean exhausted = false;
}
