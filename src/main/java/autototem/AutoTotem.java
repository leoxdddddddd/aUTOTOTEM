package autototem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AutoTotem implements ClientModInitializer {
    private final Random random = new Random();
    private boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("AutoTotem ON/OFF", GLFW.GLFW_KEY_K, "AutoTotem"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("AutoTotem: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            if (enabled) equip(client);
        });
    }

    private void equip(MinecraftClient client) {
        var player = client.player;
        if (player == null || client.interactionManager == null) return;
        if (!player.isAlive() || player.isSpectator()) return;
        // Con un cofre u otro contenedor abierto, los slots cambian
        if (player.currentScreenHandler != player.playerScreenHandler) return;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        List<Integer> totems = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            if (player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) totems.add(i);
        }
        if (totems.isEmpty()) return;

        int index = totems.get(random.nextInt(totems.size()));
        int slot = index < 9 ? index + 36 : index; // la hotbar es 36-44 en pantalla

        // Botón 40 = intercambiar con la mano secundaria
        client.interactionManager.clickSlot(
                player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, player);
    }
}
