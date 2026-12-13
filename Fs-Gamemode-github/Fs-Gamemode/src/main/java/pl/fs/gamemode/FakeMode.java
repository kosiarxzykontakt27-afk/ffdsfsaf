package pl.fs.gamemode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import pl.fs.gamemode.mixin.PlayerListEntryAccessor;

import java.util.ArrayList;
import java.util.List;

public final class FakeMode {
    private static boolean active;
    private static Vec3d pos;
    private static float yaw, pitch, flySpeed;
    private static int slot;
    private static GameMode realMode;
    private static boolean allowFlying, flying, creative, invulnerable, modifyWorld;
    private static final List<ItemStack> inventory = new ArrayList<>();

    public static boolean isActive() { return active; }

    public static void reset() {
        active = false;
        inventory.clear();
    }

    public static int start(GameMode mode) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return 0;

        if (!active) {
            if (!p.isOnGround() || p.hasVehicle()) {
                message("Stan na ziemi (nie w pojezdzie) i sprobuj jeszcze raz.");
                return 0;
            }
            pos = p.getPos();
            yaw = p.getYaw();
            pitch = p.getPitch();
            slot = p.getInventory().selectedSlot;
            realMode = mc.interactionManager.getCurrentGameMode();
            PlayerAbilities a = p.getAbilities();
            allowFlying = a.allowFlying;
            flying = a.flying;
            creative = a.creativeMode;
            invulnerable = a.invulnerable;
            modifyWorld = a.allowModifyWorld;
            flySpeed = a.getFlySpeed();
            inventory.clear();
            for (int i = 0; i < p.getInventory().size(); i++) {
                inventory.add(p.getInventory().getStack(i).copy());
            }
            active = true; // od teraz pakiety sa blokowane
        }

        setMode(mode);
        if (mode == GameMode.SPECTATOR) p.getAbilities().flying = true;
        message("Fake " + mode.getName() + " (tylko u ciebie). Wylacz: /gm stop");
        return 1;
    }

    public static int stop() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (!active || p == null || mc.world == null || mc.interactionManager == null) return 0;

        mc.setScreen(null);
        mc.interactionManager.cancelBlockBreaking();
        // cofa fake postawione i zniszczone bloki
        mc.world.handlePlayerActionResponse(Integer.MAX_VALUE);

        setMode(realMode);
        PlayerAbilities a = p.getAbilities();
        a.allowFlying = allowFlying;
        a.flying = flying;
        a.creativeMode = creative;
        a.invulnerable = invulnerable;
        a.allowModifyWorld = modifyWorld;
        a.setFlySpeed(flySpeed);

        for (int i = 0; i < inventory.size(); i++) {
            p.getInventory().setStack(i, inventory.get(i));
        }
        p.getInventory().selectedSlot = slot;

        p.noClip = false;
        p.setSprinting(false);
        p.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, pitch);
        p.setVelocity(Vec3d.ZERO);

        reset();
        message("Wylaczone, wrociles na swoje miejsce.");
        return 1;
    }

    private static void setMode(GameMode mode) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.interactionManager.setGameMode(mode);
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (entry != null) ((PlayerListEntryAccessor) entry).fs$setGameMode(mode);
    }

    private static void message(String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.sendMessage(Text.literal("[Fs-Gamemode] " + text), false);
    }
}
