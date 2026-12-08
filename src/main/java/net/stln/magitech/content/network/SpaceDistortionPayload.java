package net.stln.magitech.content.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.stln.magitech.Magitech;

/**
 * クライアントへ球状の空間歪み波面を伝えます。
 * Carries a spherical space-distortion wavefront to a client.
 */
public record SpaceDistortionPayload(
        double originX,
        double originY,
        double originZ,
        float maxRadius,
        float shellThickness,
        float maxDisplacementBlocks,
        int durationTicks,
        boolean easeOutMotion
) implements CustomPacketPayload {
    public static final Type<SpaceDistortionPayload> TYPE = new Type<>(Magitech.id("space_distortion"));
    private static final StreamCodec<ByteBuf, Vec3> VEC3_CODEC = StreamCodec.of(
            (buffer, vector) -> {
                buffer.writeDouble(vector.x);
                buffer.writeDouble(vector.y);
                buffer.writeDouble(vector.z);
            },
            buffer -> new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())
    );
    public static final StreamCodec<ByteBuf, SpaceDistortionPayload> STREAM_CODEC = StreamCodec.composite(
            VEC3_CODEC,
            SpaceDistortionPayload::origin,
            ByteBufCodecs.FLOAT,
            SpaceDistortionPayload::maxRadius,
            ByteBufCodecs.FLOAT,
            SpaceDistortionPayload::shellThickness,
            ByteBufCodecs.FLOAT,
            SpaceDistortionPayload::maxDisplacementBlocks,
            ByteBufCodecs.VAR_INT,
            SpaceDistortionPayload::durationTicks,
            ByteBufCodecs.BOOL,
            SpaceDistortionPayload::easeOutMotion,
            (origin, radius, thickness, displacement, duration, easeOut) -> new SpaceDistortionPayload(
                    origin.x,
                    origin.y,
                    origin.z,
                    radius,
                    thickness,
                    displacement,
                    duration,
                    easeOut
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
