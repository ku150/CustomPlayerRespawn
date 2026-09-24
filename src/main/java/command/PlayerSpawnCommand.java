package command;

import config.ConfigManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import util.Util;



public class PlayerSpawnCommand {

    public static void register(){
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("cspawns")
                    .requires(Util::hasAdminPermission)
                    .then(Commands.literal("reload")
                            .executes(context -> {
                                ConfigManager.load();
                                context.getSource().sendSuccess(() -> Component.literal("Config has been loaded!"), false);
                                return 1;
                            })
                    )
                    .then(Commands.literal("setPLayerSpawn")
                            .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                    .executes(context -> {
                                        BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
                                        ConfigManager.CONFIG.x = pos.getX();
                                        ConfigManager.CONFIG.y = pos.getY();
                                        ConfigManager.CONFIG.z = pos.getZ();

                                        ConfigManager.save();

                                        context.getSource().sendSuccess(() -> Component.literal("Nuevo spawn establecido en: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), false);
                                        return 1;

                                    })
                            )
                    )
            );

        });
    }
}
