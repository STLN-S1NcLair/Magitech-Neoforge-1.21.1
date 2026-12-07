package net.stln.magitech.content.network;

import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stln.magitech.core.api.vfx.camera.CameraShakeClientHandler;

/**
 * 受信した振動要求をクライアントのメインスレッドへ渡します。
 * Forwards received shake requests to the client main thread.
 */
public final class CameraShakePayloadHandler {
    private CameraShakePayloadHandler() {
    }

    public static void handle(CameraShakePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = context.player().level();
            if (FMLEnvironment.dist == Dist.CLIENT) {
                CameraShakeClientHandler.start(
                        level,
                        payload.origin(),
                        payload.maxAngleDegrees(),
                        payload.maxTranslationBlocks(),
                        payload.radius(),
                        payload.durationTicks()
                );
            }
        });
    }
}
