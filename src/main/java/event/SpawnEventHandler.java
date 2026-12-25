package event;

import config.ConfigManager;
import config.SpawnConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SpawnEventHandler {

    private static final Set<ServerPlayer> PENDING_TELEPORTS = ConcurrentHashMap.newKeySet();

    public static void register() {
        // 1. Al morir o al salir del End por primera vez (créditos)
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (shouldRedirectToCustomSpawn(newPlayer)) {
                PENDING_TELEPORTS.add(newPlayer);
            }
        });

        // 2. Al entrar por primera vez al servidor
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = ((ServerPlayerConnection) handler).getPlayer();
            Stat<Identifier> identifierStat = Stats.CUSTOM.get(Stats.LEAVE_GAME);
            int timesLeft = player.getStats().getValue(identifierStat);

            if (timesLeft == 0 && shouldRedirectToCustomSpawn(player)) {
                PENDING_TELEPORTS.add(player);
            }
        });

        // 3. Al cruzar el portal del End hacia el Overworld
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            if (origin.dimension() == Level.END && destination.dimension() == Level.OVERWORLD) {
                if (shouldRedirectToCustomSpawn(player)) {
                    // Lo añadimos a la cola de fin de tick para que el portal termine primero
                    PENDING_TELEPORTS.add(player);
                }
            }
        });

        // 4. Ejecutamos los teletransportes pendientes al final del tick
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!PENDING_TELEPORTS.isEmpty()) {
                for (ServerPlayer player : PENDING_TELEPORTS) {
                    teleportToCustomSpawn(player);
                }
                PENDING_TELEPORTS.clear();
            }
        });
    }

    private static boolean shouldRedirectToCustomSpawn(ServerPlayer player) {
        String className = player.getClass().getName().toLowerCase();
        if (className.contains("fake") || className.contains("carpet")) {
            return false;
        }

        if (player.entityTags().contains("cs_returning")) {
            return false;
        }

        if (player.getRespawnConfig() == null) {
            return true;
        }
        // Comprobamos con el método nativo de Mojang si el bloque de su cama sigue existiendo
        TeleportTransition check = player.findRespawnPositionAndUseSpawnBlock(
                false,
                TeleportTransition.DO_NOTHING
        );
        return check.missingRespawnBlock();
    }

    private static void teleportToCustomSpawn(ServerPlayer player) {
        SpawnConfig config = ConfigManager.CONFIG;

        // Por defecto, mandamos al jugador a la dimensión del Overworld
        //ServerLevel world = player.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
        ServerLevel world = player.level();

        if (world != null) {

            // Sumamos 0.5 a las coordenadas X y Z para que el jugador
            // aparezca en el centro exacto del bloque y no en un borde.
            BlockPos targetPos = new BlockPos(config.x , config.y, config.z);

            boolean feetBlocked = !world.getBlockState(targetPos).getCollisionShape(world, targetPos).isEmpty();
            boolean headBlocked = !world.getBlockState(targetPos.above()).getCollisionShape(world, targetPos.above()).isEmpty();
            if(feetBlocked || headBlocked){
                int safeY = world.getHeight(Heightmap.Types.MOTION_BLOCKING, config.x, config.z);
                targetPos = new BlockPos(config.x, safeY, config.z);
            }
            Vec3 targetVec = new Vec3(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5);
            Vec3 velocity = Vec3.ZERO;

            TeleportTransition transition = new TeleportTransition(
                    world,
                    targetVec,
                    velocity,
                    config.yaw,
                    config.pitch,
                    false,
                    false,
                    Set.of(),
                    TeleportTransition.DO_NOTHING
            );

            player.setPos(targetPos.getX(), targetPos.getY(), targetPos.getZ());

            player.teleport(transition);

        }
    }
}
