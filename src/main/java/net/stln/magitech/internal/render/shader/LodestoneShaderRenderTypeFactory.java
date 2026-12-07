package net.stln.magitech.internal.render.shader;

import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.stln.magitech.core.api.vfx.shader.ShaderRenderTypeRequest;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Lodestone描画経路向けに共通RenderType要求を変換してキャッシュします。
 * Converts and caches shared render-type requests for Lodestone rendering paths.
 */
@OnlyIn(Dist.CLIENT)
public final class LodestoneShaderRenderTypeFactory {
    private static final int MAX_CACHED_RENDER_TYPES = 512;
    private static final LodestoneShaderRenderTypeFactory INSTANCE = new LodestoneShaderRenderTypeFactory();

    private final Map<ShaderRenderTypeRequest, RenderType> cache = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ShaderRenderTypeRequest, RenderType> eldest) {
            return size() > MAX_CACHED_RENDER_TYPES;
        }
    };

    private LodestoneShaderRenderTypeFactory() {
    }

    public static LodestoneShaderRenderTypeFactory instance() {
        return INSTANCE;
    }

    public synchronized LodestoneRenderType getOrCreate(ShaderRenderTypeRequest request) {
        Objects.requireNonNull(request, "request");
        RenderType cached = cache.get(request);
        if (cached instanceof LodestoneRenderType lodestoneRenderType) {
            return lodestoneRenderType;
        }

        LodestoneRenderType renderType = new LodestoneRenderType(
                request.name(),
                request.program().vertexFormat(),
                request.mode(),
                256,
                false,
                true,
                request.createCompositeState(),
                null
        );
        cache.put(request, renderType);
        return renderType;
    }
}
