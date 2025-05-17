package net.onelitefeather.ducula;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DuculaMod implements ModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DuculaMod.class);

    @Override
    public void onInitialize() {
        LOGGER.info("DuculaMod is initializing!");
    }
}
