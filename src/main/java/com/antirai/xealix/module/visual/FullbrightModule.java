package com.antirai.xealix.module.visual;

import com.antirai.xealix.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FullbrightModule extends Module {

    public FullbrightModule() {
        super("Fullbright", "Максимальная видимость в тёмных базах и пещерах", true);
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (client.player != null) {
            client.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION,
                    400,
                    0,
                    false,
                    false,
                    false
            ));
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
