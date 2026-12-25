package com.oliver.erydon.network;

import com.oliver.erydon.state.AuthoredBlockSettings;
import com.oliver.erydon.state.ClusterManualLockState;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

import java.util.Collection;
import java.util.List;

public final class AuthoredSettingsNetworking {
    public static final CustomPayload.Id<Update> UPDATE =
            new CustomPayload.Id<>(Identifier.of("erydon", "authored_block_settings"));
    public static final int MAX_ENTRIES = 4096;

    private AuthoredSettingsNetworking() {}

    public record Update(Identifier dimension, long[] positions, int[] values) implements CustomPayload {
        static final PacketCodec<PacketByteBuf, Update> CODEC = PacketCodec.of(Update::write, Update::read);

        @Override
        public Id<Update> getId() {
            return UPDATE;
        }

        private void write(PacketByteBuf buf) {
            buf.writeIdentifier(dimension);
            buf.writeVarInt(positions.length);
            for (int i = 0; i < positions.length; i++) {
                buf.writeLong(positions[i]);
                buf.writeShort(values[i]);
            }
        }

        private static Update read(PacketByteBuf buf) {
            Identifier dimension = buf.readIdentifier();
            int count = buf.readVarInt();
            if (count < 0 || count > MAX_ENTRIES || buf.readableBytes() != count * (Long.BYTES + Short.BYTES)) {
                buf.skipBytes(buf.readableBytes());
                return new Update(dimension, new long[0], new int[0]);
            }
            long[] positions = new long[count];
            int[] values = new int[count];
            for (int i = 0; i < count; i++) {
                positions[i] = buf.readLong();
                values[i] = buf.readUnsignedShort();
            }
            return new Update(dimension, positions, values);
        }
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(UPDATE, Update.CODEC);
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            var changes = ClusterManualLockState.get(world).changedByChunk();
            for (Long2ObjectMap.Entry<LongSet> entry : changes.long2ObjectEntrySet()) {
                send(world, entry.getValue(), PlayerLookup.tracking(world, new ChunkPos(entry.getLongKey())));
            }
            changes.clear();
        });
    }

    public static void onChunkSent(ServerPlayerEntity player, ChunkPos chunk) {
        ServerWorld world = player.getServerWorld();
        send(world, ClusterManualLockState.get(world).authoredInChunk(chunk.toLong()), List.of(player));
    }

    private static void send(ServerWorld world, LongSet positions, Collection<ServerPlayerEntity> players) {
        if (positions.isEmpty() || players.isEmpty()) return;
        List<ServerPlayerEntity> receivers = players.stream()
                .filter(player -> ServerPlayNetworking.canSend(player, UPDATE)).toList();
        if (receivers.isEmpty()) return;
        LongIterator it = positions.iterator();
        int remaining = positions.size();
        while (remaining > 0) {
            int count = Math.min(MAX_ENTRIES, remaining);
            long[] batch = new long[count];
            int[] values = new int[count];
            for (int i = 0; i < count; i++) {
                batch[i] = it.nextLong();
                values[i] = AuthoredBlockSettings.packed(world, BlockPos.fromLong(batch[i])) & 0xffff;
            }
            Update update = new Update(world.getRegistryKey().getValue(), batch, values);
            receivers.forEach(player -> ServerPlayNetworking.send(player, update));
            remaining -= count;
        }
    }
}
