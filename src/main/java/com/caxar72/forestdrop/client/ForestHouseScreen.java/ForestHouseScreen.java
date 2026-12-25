package com.caxar72.forestdrop.client;

import com.caxar72.forestdrop.ForestHouseManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class ForestHouseScreen extends Screen {

    private final BlockPos housePos;

    public ForestHouseScreen(BlockPos housePos) {
        super(Text.literal("Улучшение дома"));
        this.housePos = housePos;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Улучшить дом"),
            button -> {
                ForestHouseManager.upgrade(housePos);
                this.init(this.client, this.width, this.height);
            }
        ).dimensions(centerX - 70, this.height / 2 + 15, 140, 25).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        context.fill(centerX - 110, centerY - 85,
                     centerX + 110, centerY + 75, 0xEE183323);

        context.drawCenteredTextWithShadow(
            textRenderer, "УЛУЧШЕНИЕ ДОМА",
            centerX, centerY - 65, 0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
            textRenderer,
            "Уровень " + ForestHouseManager.getLevel(housePos) + " / 4",
            centerX, centerY - 25, 0xA8E6B0
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
