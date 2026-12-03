package com.antirai.xealix;

import com.antirai.xealix.module.Module;
import com.antirai.xealix.module.ModuleManager;
import com.antirai.xealix.render.HudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class XealixClient implements ClientModInitializer {

    public static final String CLIENT_NAME = "Xealix";
    public static final String AUTHOR_TAG = "by Anti Rai";

    private static ModuleManager moduleManager;
    private static HudRenderer hudRenderer;
    private static KeyBinding toggleHudKey;

    @Override
    public void onInitializeClient() {
        moduleManager = new ModuleManager();
        hudRenderer = new HudRenderer(moduleManager);

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.xealix.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.xealix.visual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }
            while (toggleHudKey.wasPressed()) {
                hudRenderer.toggleHud();
            }
            for (Module module : moduleManager.getModules()) {
                if (module.isEnabled()) {
                    module.onTick(client);
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> hudRenderer.render(drawContext));

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            for (Module module : moduleManager.getModules()) {
                if (module.isEnabled()) {
                    module.onWorldRender(context);
                }
            }
        });
    }

    public static ModuleManager getModuleManager() {
        return moduleManager;
    }
}
