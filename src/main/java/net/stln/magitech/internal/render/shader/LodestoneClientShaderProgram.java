package net.stln.magitech.internal.render.shader;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.stln.magitech.core.api.vfx.shader.ClientShaderProgram;
import net.stln.magitech.core.api.vfx.shader.ShaderUniformSet;
import team.lodestar.lodestone.systems.rendering.shader.ExtendedShaderInstance;
import team.lodestar.lodestone.systems.rendering.shader.ShaderHolder;

import java.util.Map;
import java.util.Optional;

/**
 * Lodestone ShaderHolderを共通クライアントシェーダーAPIへ接続します。
 * Adapts Lodestone ShaderHolder to the shared client shader API.
 */
@OnlyIn(Dist.CLIENT)
public final class LodestoneClientShaderProgram implements ClientShaderProgram {
    private final ResourceLocation id;
    private final VertexFormat vertexFormat;
    private final ShaderHolder holder;

    public LodestoneClientShaderProgram(ResourceLocation id, VertexFormat vertexFormat) {
        this.id = id;
        this.vertexFormat = vertexFormat;
        holder = new ShaderHolder(id, vertexFormat);
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public VertexFormat vertexFormat() {
        return vertexFormat;
    }

    @Override
    public Optional<ShaderInstance> shader() {
        return Optional.ofNullable(holder.getShaderInstance());
    }

    @Override
    public void register(RegisterShadersEvent event) {
        holder.register(event);
    }

    @Override
    public void applyUniforms(ShaderUniformSet uniforms) {
        ExtendedShaderInstance shader = holder.getShaderInstance();
        if (shader == null) {
            return;
        }

        for (Map.Entry<String, ShaderUniformSet.UniformValue> entry : uniforms.uniforms().entrySet()) {
            ShaderUniformSet.UniformValue value = entry.getValue();
            if (value instanceof ShaderUniformSet.FloatUniform floatUniform) {
                applyFloatUniform(shader, entry.getKey(), floatUniform.values());
            } else if (value instanceof ShaderUniformSet.IntUniform intUniform) {
                shader.safeGetUniform(entry.getKey()).set(intUniform.value());
            }
        }
    }

    @Override
    public void resetUniforms() {
        ExtendedShaderInstance shader = holder.getShaderInstance();
        if (shader != null) {
            shader.setUniformDefaults();
        }
    }

    private static void applyFloatUniform(
            ExtendedShaderInstance shader,
            String name,
            java.util.List<Float> values
    ) {
        switch (values.size()) {
            case 1 -> shader.safeGetUniform(name).set(values.getFirst());
            case 2 -> shader.safeGetUniform(name).set(values.get(0), values.get(1));
            case 3 -> shader.safeGetUniform(name).set(values.get(0), values.get(1), values.get(2));
            case 4 -> shader.safeGetUniform(name).set(values.get(0), values.get(1), values.get(2), values.get(3));
            default -> throw new IllegalArgumentException("Unsupported float uniform size: " + values.size());
        }
    }
}
