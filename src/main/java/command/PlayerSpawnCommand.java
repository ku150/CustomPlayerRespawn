package command;

import config.ConfigManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import util.Util;



public class PlayerSpawnCommand {

    public static void register(){
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("CustomPlayerSpawn")
                    .requires(commandSourceStack -> Util.hasAdminPermission(commandSourceStack, "2"))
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
                                        Vec2 rot = context.getSource().getRotation();
                                        ConfigManager.CONFIG.x = pos.getX();
                                        ConfigManager.CONFIG.y = pos.getY();
                                        ConfigManager.CONFIG.z = pos.getZ();
                                        ConfigManager.CONFIG.yaw = rot.y;
                                        ConfigManager.CONFIG.pitch = rot.x;

                                        ConfigManager.save();

                                        context.getSource().sendSuccess(() -> Component.literal(
                                                "Nuevo spawn establecido en: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()
                                                        + " (Yaw: " + rot.y + ", Pitch: " + rot.x + ")"
                                        ), false);
                                        return 1;

                                    })
                                    .then(Commands.argument("rotation", RotationArgument.rotation())
                                            .executes(context -> {
                                                BlockPos pos = BlockPosArgument.getLoadedBlockPos(context,"pos");
                                                Vec2 rot = RotationArgument.getRotation(context, "rotation").getRotation(context.getSource());
                                                ConfigManager.CONFIG.x = pos.getX();
                                                ConfigManager.CONFIG.y = pos.getY();
                                                ConfigManager.CONFIG.z = pos.getZ();
                                                ConfigManager.CONFIG.yaw = rot.y;
                                                ConfigManager.CONFIG.pitch = rot.x;
                                                ConfigManager.save();
                                                context.getSource().sendSuccess(() -> Component.literal(
                                                        "Nuevo spawn establecido en: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()
                                                                + " (Yaw: " + rot.y + ", Pitch: " + rot.x + ")"
                                                ), false);
                                                return 1;
                                            }))
                            )
                    )
            );

        });
    }
}
