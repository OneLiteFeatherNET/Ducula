package net.onelitefeather.ducula.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.onelitefeather.ducula.client.input.RegionSelectKey;
import net.onelitefeather.ducula.client.network.PacketListener;
import net.onelitefeather.ducula.client.render.RegionRenderer;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DuculaModClient implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger(DuculaModClient.class);
    private PacketListener packetListener;
    private RegionStoreService regionStore;
    private RegionRenderer regionRenderer;

    @Override
    public void onInitializeClient() {
        LOGGER.info("DuculaModClient is initializing!");
        this.regionStore = new RegionStoreService();
        this.packetListener = new PacketListener(this.regionStore);
        this.packetListener.registerGlobalReceiver();

        this.regionRenderer = new RegionRenderer(this.regionStore);
        this.regionRenderer.register();

        new RegionSelectKey(this.regionStore).register();
    }

    public PacketListener getPacketListener() {
        return packetListener;
    }

    public RegionStoreService getRegionStore() {
        return regionStore;
    }

    public RegionRenderer getRegionRenderer() {
        return regionRenderer;
    }

    public static ModContainer getModContainer() {
        var containerOpt = FabricLoader.getInstance().getModContainer("ducula");
        return containerOpt.orElse(null);
    }

    public static String getVersion() {
        return getModContainer().getMetadata().getVersion().getFriendlyString();
    }
}
