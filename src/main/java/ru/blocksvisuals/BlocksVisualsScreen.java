
package ru.blocksvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public final class BlocksVisualsScreen extends Screen {
    private long openedAt;
    private boolean texturesEnabled = false;

    public BlocksVisualsScreen() {
        super(Text.literal("Blocks Visuals"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();

        int panelWidth = 310;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - 210) / 2;

        addDrawableChild(ButtonWidget.builder(textureLabel(), button -> {
            texturesEnabled = !texturesEnabled;
            button.setMessage(textureLabel());
        }).dimensions(left + 22, top + 104, panelWidth - 44, 30).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Закрыть"),
                button -> this.close()
        ).dimensions(left + 22, top + 158, panelWidth - 44, 28).build());
    }

    private Text textureLabel() {
        return Text.literal("Текстуры: " + (texturesEnabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99060A12);

        float t = MathHelper.clamp(
                (System.currentTimeMillis() - openedAt) / 220.0f,
                0.0f, 1.0f
        );

        float eased = 1.0f - (1.0f - t) * (1.0f - t);

        int panelWidth = 310;
        int panelHeight = 210;
        int left = (width - panelWidth) / 2;
        int targetTop = (height - panelHeight) / 2;
        int top = targetTop + Math.round((1.0f - eased) * 24.0f);

        context.fill(left - 1, top - 1,
                left + panelWidth + 1, top + panelHeight + 1, 0xFF53627A);
        context.fill(left, top,
                left + panelWidth, top + panelHeight, 0xF0141B29);
        context.fill(left, top,
                left + panelWidth, top + 2, 0xFF8DAEFF);

        context.drawText(textRenderer, "BLOCKS VISUALS",
                left + 22, top + 22, 0xFFF2F5FF, false);
        context.drawText(textRenderer, "ВИЗУАЛЬНЫЙ ЦЕНТР",
                left + 22, top + 42, 0xFF9BAAC5, false);
        context.drawText(textRenderer, "Настройки клиента",
                left + 22, top + 78, 0xFFE2E9F8, false);
        context.drawText(textRenderer, "Переключатель интерфейса уже работает.",
                left + 22, top + 142, 0xFF8F9BB0, false);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

