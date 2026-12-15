package net.stln.magitech.content.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stln.magitech.Magitech;
import org.jetbrains.annotations.NotNull;

public record RiftSpawnerRewardVFXPayload(int entityId) implements CustomPacketPayload {
    public static final Type<RiftSpawnerRewardVFXPayload> TYPE = new Type<>(Magitech.id("rift_spawner_reward_vfx"));
    public static final StreamCodec<ByteBuf, RiftSpawnerRewardVFXPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            RiftSpawnerRewardVFXPayload::entityId,
            RiftSpawnerRewardVFXPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        RiftSpawnerRewardVFXPayloadHandler.handle(this, context);
    }
}
