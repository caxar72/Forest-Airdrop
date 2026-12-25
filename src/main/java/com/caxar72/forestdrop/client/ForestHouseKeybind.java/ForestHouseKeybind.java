package com.caxar72.forestdrop.client;

import com.caxar72.forestdrop.ForestHouseManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ForestHouseKeybind {

    private static KeyBinding openHouseMenu;

    public static void register() {
        KeyBinding.Category category =
            new KeyBinding.Category(Identifier.of("forest_airdrop", "house"));

        openHouseMenu = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.forest_airdrop.house_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                category
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHouseMenu.wasPressed()) {
                if (client.player == null || client.world == null) continue;

                var house = ForestHouseManager.getNearestHouse(
                    client.player.getBlockPos(), 10
                );

                if (house == null) {
                    client.player.sendMessage(
                        Text.literal("§cРядом нет твоего дома!"),
                        false
                    );
                } else {
                    client.setScreen(new ForestHouseScreen());
                    
                }
            }
        });
    }
}
