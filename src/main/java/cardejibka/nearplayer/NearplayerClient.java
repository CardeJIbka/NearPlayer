package cardejibka.nearplayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NearplayerClient implements ClientModInitializer {
    private static KeyBinding openSettingsKey;

    private static NearPlayerHud hudInstance;

    @Override
    public void onInitializeClient() {
        hudInstance = new NearPlayerHud();
        HudRenderCallback.EVENT.register(hudInstance);

        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nearplayer.opensettings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.nearplayer"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettingsKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new NearPlayerSettingsScreen(null, hudInstance));
                }
            }
        });
    }

    public static NearPlayerHud getHud() {
        return hudInstance;
    }
}