package net.stln.magitech.content.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.block_entity.RiftSpawnerBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record RiftSpawnerPortalEventPayload(
        BlockPos spawnerPos,
        UUID patchId,
        Kind kind,
        double worldX,
        double worldZ,
        long openedAt,
        long eventTick,
        float closeScale
) implements CustomPacketPayload {
    public static final Type<RiftSpawnerPortalEventPayload> TYPE = new Type<>(Magitech.id("rift_spawner_portal_event"));
    private static final StreamCodec<ByteBuf, Kind> KIND_CODEC = ByteBufCodecs.VAR_INT.map(Kind::byId, Kind::id);
    public static final StreamCodec<ByteBuf, RiftSpawnerPortalEventPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> {
                BlockPos.STREAM_CODEC.encode(buffer, payload.spawnerPos());
                UUIDUtil.STREAM_CODEC.encode(buffer, payload.patchId());
                KIND_CODEC.encode(buffer, payload.kind());
                buffer.writeDouble(payload.worldX());
                buffer.writeDouble(payload.worldZ());
                buffer.writeLong(payload.openedAt());
                buffer.writeLong(payload.eventTick());
                buffer.writeFloat(payload.closeScale());
            },
            buffer -> new RiftSpawnerPortalEventPayload(
                    BlockPos.STREAM_CODEC.decode(buffer),
                    UUIDUtil.STREAM_CODEC.decode(buffer),
                    KIND_CODEC.decode(buffer),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readLong(),
                    buffer.readLong(),
                    buffer.readFloat()
            )
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().level().getBlockEntity(spawnerPos) instanceof RiftSpawnerBlockEntity blockEntity) {
                blockEntity.handlePortalEvent(this);
            }
        });
    }

    public enum Kind {
        OPEN(0),
        SPAWN(1),
        CANCEL(2);

        private final int id;

        Kind(int id) {
            this.id = id;
        }

        private int id() {
            return id;
        }

        private static Kind byId(int id) {
            for (Kind kind : values()) {
                if (kind.id == id) {
                    return kind;
                }
            }
            return CANCEL;
        }
    }
}
