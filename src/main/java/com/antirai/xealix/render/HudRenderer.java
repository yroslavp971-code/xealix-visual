package com.antirai.xealix.render;

import com.antirai.xealix.XealixClient;
import com.antirai.xealix.module.Module;
import com.antirai.xealix.module.ModuleManager;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class HudRenderer {

    private final ModuleManager moduleManager;
    private boolean hudVisible = true;

    public HudRenderer(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public void toggleHud() {
        this.hudVisible = !this.hudVisible;
    }

    public void render(DrawContext context) {
        if (!hudVisible) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        // Верхний левый блок: Xealix + снизу by Anti Rai
        int x = 8;
        int y = 8;
        int titleWidth = textRenderer.getWidth(XealixClient.CLIENT_NAME);
        int authorWidth = textRenderer.getWidth(XealixClient.AUTHOR_TAG);
        int boxWidth = Math.max(titleWidth, authorWidth) + 12;
        int boxHeight = 25;

        context.fill(x, y, x + boxWidth, y + boxHeight, MonochromeTheme.PANEL_BLACK);
        context.drawBorder(x, y, boxWidth, boxHeight, MonochromeTheme.BORDER_GRAY);
        context.fill(x, y, x + 2, y + boxHeight, MonochromeTheme.PURE_WHITE);

        context.drawTextWithShadow(textRenderer, XealixClient.CLIENT_NAME, x + 6, y + 4, MonochromeTheme.PURE_WHITE);
        context.drawTextWithShadow(textRenderer, XealixClient.AUTHOR_TAG, x + 6, y + 14, MonochromeTheme.MUTED_GRAY);

        // Правый верхний список активных визуальных модулей
        List<Module> activeModules = moduleManager.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> textRenderer.getWidth(m.getName())).reversed())
                .collect(Collectors.toList());

        int listY = 8;
        for (Module module : activeModules) {
            String name = module.getName();
            int width = textRenderer.getWidth(name);
            int entryX = screenWidth - width - 12;

            context.fill(entryX - 2, listY, screenWidth - 6, listY + 12, MonochromeTheme.ELEVATED_DARK);
            context.fill(screenWidth - 7, listY, screenWidth - 6, listY + 12, MonochromeTheme.PURE_WHITE);
            context.drawTextWithShadow(textRenderer, name, entryX, listY + 2, MonochromeTheme.PURE_WHITE);
            listY += 13;
        }

        // Нижняя подпись авторства в чёрно-белом стиле
        String footer = XealixClient.CLIENT_NAME + " — " + XealixClient.AUTHOR_TAG;
        int footerWidth = textRenderer.getWidth(footer);
        context.drawTextWithShadow(
                textRenderer,
                footer,
                (screenWidth - footerWidth) / 2,
                screenHeight - 12,
                MonochromeTheme.MUTED_GRAY
        );
    }
}
