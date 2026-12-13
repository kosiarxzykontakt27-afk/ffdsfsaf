package pl.fs.gamemode.mixin;

import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fs.gamemode.FakeMode;

@Mixin(ClientCommonNetworkHandler.class)
public class ConnectionMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void fs$block(Packet<?> packet, CallbackInfo ci) {
        if (!FakeMode.isActive()) return;
        if (packet instanceof PlayerMoveC2SPacket
                || packet instanceof PlayerInputC2SPacket
                || packet instanceof ClientCommandC2SPacket
                || packet instanceof PlayerActionC2SPacket
                || packet instanceof PlayerInteractBlockC2SPacket
                || packet instanceof PlayerInteractEntityC2SPacket
                || packet instanceof PlayerInteractItemC2SPacket
                || packet instanceof HandSwingC2SPacket
                || packet instanceof UpdateSelectedSlotC2SPacket
                || packet instanceof UpdatePlayerAbilitiesC2SPacket
                || packet instanceof ClickSlotC2SPacket
                || packet instanceof ButtonClickC2SPacket
                || packet instanceof CreativeInventoryActionC2SPacket
                || packet instanceof PickItemFromBlockC2SPacket
                || packet instanceof PickItemFromEntityC2SPacket
                || packet instanceof SpectatorTeleportC2SPacket) {
            ci.cancel();
        }
    }
}
