package pl.fs.gamemode.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fs.gamemode.FakeMode;

@Mixin(ClientPlayNetworkHandler.class)
public class PlayHandlerMixin {
    // serwer cie teleportuje: najpierw wylacz fake tryb
    @Inject(method = "onPlayerPositionLook", at = @At("HEAD"))
    private void fs$teleport(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isOnThread()) FakeMode.stop();
    }

    @Inject(method = "onPlayerRespawn", at = @At("HEAD"))
    private void fs$respawn(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        if (MinecraftClient.getInstance().isOnThread()) FakeMode.stop();
    }
}
