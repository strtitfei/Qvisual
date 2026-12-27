package com.qvisual;

import com.qvisual.config.QVisualConfig;
import com.qvisual.gui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class QVisualClient implements ClientModInitializer {

    public static final String MOD_ID = "qvisual";

    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        QVisualConfig.load();

        // Opens the ClickGUI. Key "0" on the top number row (not NumPad),
        // rebindable from the vanilla Controls screen.
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.qvisual.openmenu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_0,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Don't open the menu while the player is typing (chat, sign, book, etc).
            if (client.currentScreen != null) {
                return;
            }
            while (openMenuKey.wasPressed()) {
                MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
            }
        });
    }
}
