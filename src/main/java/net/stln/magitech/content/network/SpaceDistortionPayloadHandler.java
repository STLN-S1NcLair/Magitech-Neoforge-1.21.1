package net.stln.magitech.content.network;

import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stln.magitech.internal.render.SpaceDistortionClientHandler;

/**
 * 受信した空間歪み波面をクライアントのメインスレッドへ渡します。
 * Forwards received space-distortion wavefronts to the client main thread.
 */
public final class SpaceDistortionPayloadHandler {
    private SpaceDistortionPayloadHandler() {
    }

    public static void handle(SpaceDistortionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            if (FMLEnvironment.dist == Dist.CLIENT) {
                SpaceDistortionClientHandler.startWave(
                        level,
                        payload.origin(),
                        payload.maxRadius(),
                        payload.shellThickness(),
                        payload.maxDisplacementBlocks(),
                        payload.durationTicks(),
                        payload.easeOutMotion()
                );
            }
        });
    }
}
