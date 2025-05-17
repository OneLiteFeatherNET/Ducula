package net.onelitefeather.ducula.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DuculaModClient implements ClientModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DuculaModClient.class);

    @Override
    public void onInitializeClient() {
        LOGGER.info("DuculaModClient is initializing!");
    }
}
