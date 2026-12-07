package net.stln.magitech.core.api.vfx.shader;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Uniform付き要求からRenderTypeを生成し、直近の要求を再利用します。
 * Creates RenderTypes from uniform-bearing requests and reuses recent requests.
 */
@OnlyIn(Dist.CLIENT)
public final class ShaderRenderTypeFactory {
    private static final int MAX_CACHED_RENDER_TYPES = 512;
    private static final ShaderRenderTypeFactory INSTANCE = new ShaderRenderTypeFactory();

    private final Map<ShaderRenderTypeRequest, RenderType> cache = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ShaderRenderTypeRequest, RenderType> eldest) {
            return size() > MAX_CACHED_RENDER_TYPES;
        }
    };

    private ShaderRenderTypeFactory() {
    }

    public static ShaderRenderTypeFactory instance() {
        return INSTANCE;
    }

    public synchronized RenderType getOrCreate(ShaderRenderTypeRequest request) {
        Objects.requireNonNull(request, "request");
        RenderType cached = cache.get(request);
        if (cached != null) {
            return cached;
        }

        RenderType renderType = RenderType.create(
                request.name(),
                request.program().vertexFormat(),
                request.mode(),
                256,
                false,
                true,
                request.createCompositeState()
        );
        cache.put(request, renderType);
        return renderType;
    }

    static RenderStateShard.EmptyTextureStateShard createTextureState(ShaderUniformSet uniforms) {
        if (uniforms.textures().isEmpty()) {
            return RenderStateShard.NO_TEXTURE;
        }
        if (uniforms.textures().size() == 1) {
            ShaderUniformSet.TextureBinding binding = uniforms.textures().getFirst();
            return new RenderStateShard.TextureStateShard(binding.texture(), binding.blur(), binding.mipmap());
        }

        RenderStateShard.MultiTextureStateShard.Builder builder = RenderStateShard.MultiTextureStateShard.builder();
        for (ShaderUniformSet.TextureBinding binding : uniforms.textures()) {
            builder.add(binding.texture(), binding.blur(), binding.mipmap());
        }
        return builder.build();
    }
}
