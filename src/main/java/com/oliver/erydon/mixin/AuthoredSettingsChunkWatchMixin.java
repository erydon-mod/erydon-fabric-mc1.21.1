package com.oliver.erydon.mixin;

import com.oliver.erydon.network.AuthoredSettingsNetworking;
import net.minecraft.server.network.ChunkDataSender;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkDataSender.class)
abstract class AuthoredSettingsChunkWatchMixin {
    @Inject(method = "sendChunkData", at = @At("TAIL"))
    private static void erydon$sendAuthoredSettings(ServerPlayNetworkHandler handler, ServerWorld world,
                                                    WorldChunk chunk, CallbackInfo ci) {
        AuthoredSettingsNetworking.onChunkSent(handler.player, chunk.getPos());
    }
}
