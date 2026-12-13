package pl.fs.gamemode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class FsGamemode implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(literal("gamemode")
                .then(literal("survival").executes(c -> FakeMode.start(net.minecraft.world.GameMode.SURVIVAL)))
                .then(literal("creative").executes(c -> FakeMode.start(net.minecraft.world.GameMode.CREATIVE)))
                .then(literal("spectator").executes(c -> FakeMode.start(net.minecraft.world.GameMode.SPECTATOR)))
                .then(literal("stop").executes(c -> FakeMode.stop())));
            dispatcher.register(literal("gm")
                .then(literal("1").executes(c -> FakeMode.start(net.minecraft.world.GameMode.SURVIVAL)))
                .then(literal("2").executes(c -> FakeMode.start(net.minecraft.world.GameMode.CREATIVE)))
                .then(literal("3").executes(c -> FakeMode.start(net.minecraft.world.GameMode.SPECTATOR)))
                .then(literal("stop").executes(c -> FakeMode.stop())));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FakeMode.reset());
    }
}
