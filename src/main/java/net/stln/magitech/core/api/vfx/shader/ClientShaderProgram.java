package net.stln.magitech.core.api.vfx.shader;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.util.Optional;

/**
 * クライアントシェーダーの登録状態と描画時Uniform適用を表します。
 * Represents client shader registration state and draw-time uniform application.
 */
@OnlyIn(Dist.CLIENT)
public interface ClientShaderProgram {
    /**
     * シェーダーリソースIDを返します。
     * Returns the shader resource ID.
     */
    ResourceLocation id();

    /**
     * シェーダーが要求する頂点形式を返します。
     * Returns the vertex format required by the shader.
     */
    VertexFormat vertexFormat();

    /**
     * 現在ロードされているシェーダーを返します。
     * Returns the currently loaded shader, if available.
     */
    Optional<ShaderInstance> shader();

    /**
     * リソース再読み込みイベントへシェーダーを登録します。
     * Registers the shader with the resource reload event.
     */
    void register(RegisterShadersEvent event);

    /**
     * 指定したUniform値を現在のシェーダーへ適用します。
     * Applies the supplied uniform values to the current shader.
     */
    void applyUniforms(ShaderUniformSet uniforms);

    /**
     * シェーダーJSONに定義された既定Uniform値へ戻します。
     * Restores the default uniform values declared by the shader JSON.
     */
    void resetUniforms();

    /**
     * Uniformを適用するシェーダーステートを作成します。
     * Creates a shader state that applies the supplied uniforms when bound.
     */
    default RenderStateShard.ShaderStateShard createShaderState(ShaderUniformSet uniforms) {
        return new RenderStateShard.ShaderStateShard(() -> {
            Optional<ShaderInstance> currentShader = shader();
            if (currentShader.isPresent()) {
                resetUniforms();
                applyUniforms(uniforms);
            }
            return currentShader.orElse(null);
        });
    }
}
