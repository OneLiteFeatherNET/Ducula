package net.onelitefeather.ducula.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.onelitefeather.ducula.client.network.PacketListener;
import net.onelitefeather.ducula.client.service.RegionStoreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DuculaModClient implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger(DuculaModClient.class);
    private PacketListener packetListener;
    private RegionStoreService regionStore;

    @Override
    public void onInitializeClient() {
        LOGGER.info("DuculaModClient is initializing!");
        this.regionStore = new RegionStoreService();
        this.packetListener = new PacketListener(this.regionStore);
        this.packetListener.registerGlobalReceiver();
    }

    public PacketListener getPacketListener() {
        return packetListener;
    }

    public RegionStoreService getRegionStore() {
        return regionStore;
    }

    public static ModContainer getModContainer() {
        var containerOpt = FabricLoader.getInstance().getModContainer("ducula");
        return containerOpt.orElse(null);
    }

    public static String getVersion() {
        return getModContainer().getMetadata().getVersion().getFriendlyString();
    }
}
