package net.nerdorg.minehop.util;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class MovementUtil {
    public static Vec3 movementInputToVelocity(Vec3 movementInput, float speed, float yaw) {
        double d = movementInput.lengthSqr();
        Vec3 vec3 = (d > 1.0D ? movementInput.normalize() : movementInput).scale(speed);
        float f = Mth.sin(yaw * 0.017453292F);
        float g = Mth.cos(yaw * 0.017453292F);
        return new Vec3(vec3.x * (double)g - vec3.z * (double)f, vec3.y, vec3.z * (double)g + vec3.x * (double)f);
    }

    public static boolean isFlying(Player player) {
        return player != null && player.getAbilities().flying;
    }

    /**
     * Whether this is the player of this client, or the same player on its integrated server. Other players, such as
     * guests in a world opened to LAN, may not have the addon and keep their vanilla movement and size.
     */
    public static boolean isOwnPlayer(Player player) {
        if (player.isLocalPlayer()) { return true; }
        return player instanceof ServerPlayer serverPlayer
                && serverPlayer.level().getServer().isSingleplayerOwner(serverPlayer.nameAndId());
    }

    /**
     * A remote server always uses the vanilla crouch height and rejects moves into gaps that only fit a lower player,
     * so the crouch height can only be changed when this client also runs the server.
     */
    public static boolean canLowerCrouchHeight(Player player) {
        return isOwnPlayer(player) && (!player.isLocalPlayer() || Minecraft.getInstance().hasSingleplayerServer());
    }
}
