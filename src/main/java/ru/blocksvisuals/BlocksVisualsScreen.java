package ru.blocksvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class BlocksVisualsScreen extends Screen {
    private long openedAt;
    private boolean texturesEnabled = false;
    private Button textureButton;

    public BlocksVisualsScreen() {
        super(Component.literal("Blocks Visuals"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        int panelWidth = 310;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - 210) / 2;
        textureButton = Button.builder(textureLabel(), button -> {
            texturesEnabled = !texturesEnabled;
            button.setMessage(textureLabel());
        }).bounds(left + 22, top + 104, panelWidth - 44, 30).build();
        addRenderableWidget(textureButton);
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(left + 22, top + 158, panelWidth - 44, 28).build());
    }

    private Component textureLabel() {
        return Component.literal("Текстуры: " + (texturesEnabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x99060A12);
        float t = Mth.clamp((System.currentTimeMillis() - openedAt) / 220.0f, 0.0f, 1.0f);
        float eased = 1.0f - (1.0f - t) * (1.0f - t);
        int panelWidth = 310;
        int panelHeight = 210;
        int left = (width - panelWidth) / 2;
        int targetTop = (height - panelHeight) / 2;
        int top = targetTop + Math.round((1.0f - eased) * 24.0f);
        graphics.fill(left - 1, top - 1, left + panelWidth + 1, top + panelHeight + 1, 0xFF53627A);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0141B29);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF8DAEFF);
        graphics.drawString(font, "BLOCKS VISUALS", left + 22, top + 22, 0xFFF2F5FF, false);
        graphics.drawString(font, "ВИЗУАЛЬНЫЙ ЦЕНТР", left + 22, top + 42, 0xFF9BAAC5, false);
        graphics.drawString(font, "Настройки клиента", left + 22, top + 78, 0xFFE2E9F8, false);
        graphics.drawString(font, "Переключатель интерфейса уже работает.", left + 22, top + 142, 0xFF8F9BB0, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
