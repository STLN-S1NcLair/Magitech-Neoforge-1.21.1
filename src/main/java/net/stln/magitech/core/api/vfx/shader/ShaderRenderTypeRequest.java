package net.stln.magitech.core.api.vfx.shader;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Objects;

/**
 * シェーダー、Uniform、描画状態をまとめた不変RenderType要求です。
 * Immutable render-type request containing a shader, uniforms, and render states.
 */
@OnlyIn(Dist.CLIENT)
public final class ShaderRenderTypeRequest {
    private final String name;
    private final ClientShaderProgram program;
    private final VertexFormat.Mode mode;
    private final ShaderUniformSet uniforms;
    private final RenderStateShard.TransparencyStateShard transparency;
    private final RenderStateShard.DepthTestStateShard depthTest;
    private final RenderStateShard.CullStateShard cull;
    private final RenderStateShard.LightmapStateShard lightmap;
    private final RenderStateShard.OverlayStateShard overlay;
    private final RenderStateShard.WriteMaskStateShard writeMask;

    private ShaderRenderTypeRequest(Builder builder) {
        name = builder.name;
        program = builder.program;
        mode = builder.mode;
        uniforms = builder.uniforms;
        transparency = builder.transparency;
        depthTest = builder.depthTest;
        cull = builder.cull;
        lightmap = builder.lightmap;
        overlay = builder.overlay;
        writeMask = builder.writeMask;
    }

    public static Builder builder(String name, ClientShaderProgram program) {
        return new Builder(name, program);
    }

    public String name() {
        return name;
    }

    public ClientShaderProgram program() {
        return program;
    }

    public VertexFormat.Mode mode() {
        return mode;
    }

    public ShaderUniformSet uniforms() {
        return uniforms;
    }

    RenderStateShard.TransparencyStateShard transparency() {
        return transparency;
    }

    RenderStateShard.DepthTestStateShard depthTest() {
        return depthTest;
    }

    RenderStateShard.CullStateShard cull() {
        return cull;
    }

    RenderStateShard.LightmapStateShard lightmap() {
        return lightmap;
    }

    RenderStateShard.OverlayStateShard overlay() {
        return overlay;
    }

    RenderStateShard.WriteMaskStateShard writeMask() {
        return writeMask;
    }

    /**
     * 要求に含まれる描画状態からCompositeStateを作成します。
     * Builds a CompositeState from the render states in this request.
     */
    public RenderType.CompositeState createCompositeState() {
        return RenderType.CompositeState.builder()
                .setShaderState(program.createShaderState(uniforms))
                .setTextureState(ShaderRenderTypeFactory.createTextureState(uniforms))
                .setTransparencyState(transparency)
                .setDepthTestState(depthTest)
                .setCullState(cull)
                .setLightmapState(lightmap)
                .setOverlayState(overlay)
                .setWriteMaskState(writeMask)
                .createCompositeState(true);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ShaderRenderTypeRequest other)) {
            return false;
        }
        return name.equals(other.name)
                && program == other.program
                && mode == other.mode
                && uniforms.equals(other.uniforms)
                && transparency == other.transparency
                && depthTest == other.depthTest
                && cull == other.cull
                && lightmap == other.lightmap
                && overlay == other.overlay
                && writeMask == other.writeMask;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                name,
                System.identityHashCode(program),
                mode,
                uniforms,
                System.identityHashCode(transparency),
                System.identityHashCode(depthTest),
                System.identityHashCode(cull),
                System.identityHashCode(lightmap),
                System.identityHashCode(overlay),
                System.identityHashCode(writeMask)
        );
    }

    public static final class Builder {
        private final String name;
        private final ClientShaderProgram program;
        private VertexFormat.Mode mode = VertexFormat.Mode.QUADS;
        private ShaderUniformSet uniforms = ShaderUniformSet.builder().build();
        private RenderStateShard.TransparencyStateShard transparency = RenderStateShard.NO_TRANSPARENCY;
        private RenderStateShard.DepthTestStateShard depthTest = RenderStateShard.LEQUAL_DEPTH_TEST;
        private RenderStateShard.CullStateShard cull = RenderStateShard.CULL;
        private RenderStateShard.LightmapStateShard lightmap = RenderStateShard.LIGHTMAP;
        private RenderStateShard.OverlayStateShard overlay = RenderStateShard.NO_OVERLAY;
        private RenderStateShard.WriteMaskStateShard writeMask = RenderStateShard.COLOR_WRITE;

        private Builder(String name, ClientShaderProgram program) {
            this.name = Objects.requireNonNull(name, "name");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Render type name must not be blank");
            }
            this.program = Objects.requireNonNull(program, "program");
        }

        public Builder mode(VertexFormat.Mode mode) {
            this.mode = Objects.requireNonNull(mode, "mode");
            return this;
        }

        public Builder uniforms(ShaderUniformSet uniforms) {
            this.uniforms = Objects.requireNonNull(uniforms, "uniforms");
            return this;
        }

        public Builder transparency(RenderStateShard.TransparencyStateShard transparency) {
            this.transparency = Objects.requireNonNull(transparency, "transparency");
            return this;
        }

        public Builder depthTest(RenderStateShard.DepthTestStateShard depthTest) {
            this.depthTest = Objects.requireNonNull(depthTest, "depthTest");
            return this;
        }

        public Builder cull(RenderStateShard.CullStateShard cull) {
            this.cull = Objects.requireNonNull(cull, "cull");
            return this;
        }

        public Builder lightmap(RenderStateShard.LightmapStateShard lightmap) {
            this.lightmap = Objects.requireNonNull(lightmap, "lightmap");
            return this;
        }

        public Builder overlay(RenderStateShard.OverlayStateShard overlay) {
            this.overlay = Objects.requireNonNull(overlay, "overlay");
            return this;
        }

        public Builder writeMask(RenderStateShard.WriteMaskStateShard writeMask) {
            this.writeMask = Objects.requireNonNull(writeMask, "writeMask");
            return this;
        }

        public ShaderRenderTypeRequest build() {
            return new ShaderRenderTypeRequest(this);
        }
    }
}
