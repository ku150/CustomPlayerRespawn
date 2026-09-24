package util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public class Util {
    public static boolean hasAdminPermission(CommandSourceStack source) {
        if (source.getEntity() instanceof ServerPlayer player) {
            // Very stable OP check: compare player name against the list of OP names
            // This bypasses mapping issues with hasPermissionLevel or isOperator
            String playerName = player.getName().getString();
            for (String opName : source.getServer().getPlayerList().getOpNames()) {
                if (opName.equalsIgnoreCase(playerName)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}
