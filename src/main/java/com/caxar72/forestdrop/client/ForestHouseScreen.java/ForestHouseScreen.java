package com.caxar72.forestdrop.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ForestHouseScreen extends Screen {

    public ForestHouseScreen() {
        super(Text.literal("Улучшение дома"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        context.fill(centerX - 110, centerY - 85,
                     centerX + 110, centerY + 85, 0xEE183323);

        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "УЛУЧШЕНИЕ ДОМА",
            centerX,
            centerY - 70,
            0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "Уровень 1 / 4",
            centerX,
            centerY - 35,
            0xA8E6B0
        );

        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "Скоро: улучшение внешнего вида",
            centerX,
            centerY + 5,
            0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
            this.textRenderer,
            "Нажми ESC, чтобы закрыть",
            centerX,
            centerY + 65,
            0xAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
