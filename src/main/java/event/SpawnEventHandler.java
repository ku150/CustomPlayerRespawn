package event;

import config.ConfigManager;
import config.SpawnConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class SpawnEventHandler {

    public static void register(){
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            // Handle player respawn event
            ServerPlayer.RespawnConfig asd = newPlayer.getRespawnConfig();
            if (newPlayer.getRespawnConfig() == null) {
                teleportToCustomSpawn(newPlayer);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            // Handle player join event

            Stat<Identifier> identifierStat = Stats.CUSTOM.get(Stats.LEAVE_GAME);
            //int timesLeft = ((ServerPlayerConnection) handler).getPlayer().getStats().getOrDefault(identifierStat, 0);
            int timesLeft = ((ServerPlayerConnection) handler).getPlayer().getStats().getValue(identifierStat);
            if (timesLeft == 0 && ((ServerPlayerConnection) handler).getPlayer().getRespawnConfig() == null) {
                teleportToCustomSpawn(((ServerPlayerConnection) handler).getPlayer());
            }
        });
    }

    private static void teleportToCustomSpawn(ServerPlayer player) {
        SpawnConfig config = ConfigManager.CONFIG;

        // Por defecto, mandamos al jugador a la dimensión del Overworld
        //ServerLevel world = player.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
        ServerLevel world = player.level();

        if (world != null) {
            // Sumamos 0.5 a las coordenadas X y Z para que el jugador
            // aparezca en el centro exacto del bloque y no en un borde.
            Vec3 targetPos = new Vec3(config.x + 0.5, config.y, config.z + 0.5 );
            Vec3 velocity = Vec3.ZERO;

            TeleportTransition transition = new TeleportTransition(
                    world,
                    targetPos,
                    velocity,
                    player.getXRot(),
                    player.getYRot(),
                    false,
                    false,
                    Set.of(),
                    TeleportTransition.DO_NOTHING
            );

            player.teleport(transition);

        }
    }
}
