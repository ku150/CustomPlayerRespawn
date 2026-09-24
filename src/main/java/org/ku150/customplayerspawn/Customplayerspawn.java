package org.ku150.customplayerspawn;

import command.PlayerSpawnCommand;
import config.ConfigManager;
import event.SpawnEventHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Customplayerspawn implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("customplayerspawn");

    @Override
    public void onInitialize() {
        ConfigManager.load();
        PlayerSpawnCommand.register();
        SpawnEventHandler.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if(!ConfigManager.CONFIG.isInitialized){
                ServerLevel overworld = server.getLevel(ServerLevel.OVERWORLD);

                if(overworld != null){
                    BlockPos worldSpawn = overworld.getRespawnData().pos();
                    ConfigManager.CONFIG.x = worldSpawn.getX();
                    ConfigManager.CONFIG.y = worldSpawn.getY();
                    ConfigManager.CONFIG.z = worldSpawn.getZ();

                    ConfigManager.CONFIG.isInitialized = true;
                    ConfigManager.save();
                    LOGGER.info("Configuración nueva detectada. Spawn fijado al worldspawn original: " +
                            worldSpawn.getX() + ", " + worldSpawn.getY() + ", " + worldSpawn.getZ());
                }
            }
        });

    }
}
