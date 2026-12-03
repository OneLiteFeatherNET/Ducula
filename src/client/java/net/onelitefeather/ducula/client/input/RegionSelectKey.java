package net.onelitefeather.ducula.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.onelitefeather.ducula.client.network.packet.RegionSelectPayload;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import net.onelitefeather.ducula.client.service.RegionTargeting;
import org.lwjgl.glfw.GLFW;

/**
 * The key which selects the region the player looks at and tells the server about it.
 *
 * @param regionStore the store with the regions which can be selected
 */
public record RegionSelectKey(RegionStoreService regionStore) {

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ducula", "regions"));

    /**
     * Registers the key, it's bound to the delete key by default.
     */
    public void register() {
        KeyMapping key = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.ducula.select_region", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE, CATEGORY)
        );
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                select(client);
            }
        });
    }

    private void select(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;
        RegionTargeting.target(this.regionStore.getAll(), player.getEyePosition(), player.getViewVector(1.0f))
                .ifPresent(region -> ClientPlayNetworking.send(new RegionSelectPayload(region.id())));
    }
}
