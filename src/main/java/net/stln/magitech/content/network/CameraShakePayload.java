package net.stln.magitech.content.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.stln.magitech.Magitech;

/**
 * クライアントへカメラ振動要求を運びます。
 * Carries a camera shake request to a client.
 */
public record CameraShakePayload(
        double originX,
        double originY,
        double originZ,
        float maxAngleDegrees,
        float maxTranslationBlocks,
        float radius,
        int durationTicks
) implements CustomPacketPayload {
    public static final Type<CameraShakePayload> TYPE = new Type<>(Magitech.id("camera_shake"));
    private static final StreamCodec<ByteBuf, Vec3> VEC3_CODEC = StreamCodec.of(
            (buffer, vector) -> {
                buffer.writeDouble(vector.x);
                buffer.writeDouble(vector.y);
                buffer.writeDouble(vector.z);
            },
            buffer -> new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())
    );
    public static final StreamCodec<ByteBuf, CameraShakePayload> STREAM_CODEC = StreamCodec.composite(
            VEC3_CODEC,
            CameraShakePayload::origin,
            ByteBufCodecs.FLOAT,
            CameraShakePayload::maxAngleDegrees,
            ByteBufCodecs.FLOAT,
            CameraShakePayload::maxTranslationBlocks,
            ByteBufCodecs.FLOAT,
            CameraShakePayload::radius,
            ByteBufCodecs.VAR_INT,
            CameraShakePayload::durationTicks,
            (origin, strength, translation, effectRadius, duration) -> new CameraShakePayload(
                    origin.x,
                    origin.y,
                    origin.z,
                    strength,
                    translation,
                    effectRadius,
                    duration
            )
    );

    public Vec3 origin() {
        return new Vec3(originX, originY, originZ);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
