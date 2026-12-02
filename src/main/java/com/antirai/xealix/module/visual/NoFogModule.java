package com.antirai.xealix.module.visual;

import com.antirai.xealix.module.Module;
import net.minecraft.client.MinecraftClient;

public class NoFogModule extends Module {

    private double previousRenderDistance = -1;

    public NoFogModule() {
        super("NoFog", "Убирает плотный туман при разведке территорий", true);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            previousRenderDistance = client.options.getViewDistance().getValue();
        }
    }

    @Override
    public void onTick(MinecraftClient client) {
        // Базовый хук модуля под анархическую разведку; расширение тумана делается через Mixin к BackgroundRenderer.
    }

    public double getPreviousRenderDistance() {
        return previousRenderDistance;
    }
}
