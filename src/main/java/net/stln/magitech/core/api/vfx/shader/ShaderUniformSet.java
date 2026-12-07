package net.stln.magitech.core.api.vfx.shader;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * シェーダーへ適用する不変Uniform値と順序付きテクスチャ束縛です。
 * Immutable uniform values and ordered texture bindings for a shader.
 *
 * <p>テクスチャ束縛の順序はシェーダーJSONのSampler順と一致させます。
 * Texture bindings must follow the sampler order declared by the shader JSON.</p>
 */
@OnlyIn(Dist.CLIENT)
public final class ShaderUniformSet {
    private final Map<String, UniformValue> uniforms;
    private final List<TextureBinding> textures;

    private ShaderUniformSet(Map<String, UniformValue> uniforms, List<TextureBinding> textures) {
        this.uniforms = Collections.unmodifiableMap(new LinkedHashMap<>(uniforms));
        this.textures = List.copyOf(textures);
    }

    /**
     * Uniform値を名前順の挿入順で返します。
     * Returns the uniforms in insertion order.
     */
    public Map<String, UniformValue> uniforms() {
        return uniforms;
    }

    /**
     * Sampler順のテクスチャ束縛を返します。
     * Returns texture bindings in sampler order.
     */
    public List<TextureBinding> textures() {
        return textures;
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof ShaderUniformSet other
                && uniforms.equals(other.uniforms)
                && textures.equals(other.textures);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uniforms, textures);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * 数値Uniformを保持します。
     * Stores a numeric uniform value.
     */
    public sealed interface UniformValue permits FloatUniform, IntUniform {
    }

    /**
     * 1〜4要素の浮動小数点Uniform値です。
     * A floating-point uniform value containing one to four components.
     */
    public record FloatUniform(List<Float> values) implements UniformValue {
        public FloatUniform {
            values = List.copyOf(values);
            if (values.isEmpty() || values.size() > 4) {
                throw new IllegalArgumentException("Float uniforms must contain between one and four values");
            }
        }
    }

    /**
     * 整数Uniform値です。
     * An integer uniform value.
     */
    public record IntUniform(int value) implements UniformValue {
    }

    /**
     * Samplerへ束縛するテクスチャとサンプリング設定です。
     * A texture and sampling options bound to a sampler.
     */
    public record TextureBinding(ResourceLocation texture, boolean blur, boolean mipmap) {
        public TextureBinding {
            Objects.requireNonNull(texture, "texture");
        }
    }

    public static final class Builder {
        private final Map<String, UniformValue> uniforms = new LinkedHashMap<>();
        private final List<TextureBinding> textures = new ArrayList<>();

        private Builder() {
        }

        public Builder floatValue(String name, float value) {
            return put(name, new FloatUniform(List.of(value)));
        }

        public Builder intValue(String name, int value) {
            return put(name, new IntUniform(value));
        }

        public Builder vector(String name, float... values) {
            Objects.requireNonNull(values, "values");
            List<Float> components = new ArrayList<>(values.length);
            for (float value : values) {
                components.add(value);
            }
            return put(name, new FloatUniform(components));
        }

        public Builder texture(ResourceLocation texture, boolean blur, boolean mipmap) {
            textures.add(new TextureBinding(texture, blur, mipmap));
            return this;
        }

        public ShaderUniformSet build() {
            return new ShaderUniformSet(uniforms, textures);
        }

        private Builder put(String name, UniformValue value) {
            Objects.requireNonNull(name, "name");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Uniform name must not be blank");
            }
            uniforms.put(name, value);
            return this;
        }
    }
}
