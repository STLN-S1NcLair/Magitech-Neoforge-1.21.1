package net.stln.magitech.api.machine.inspection.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.core.api.vfx.shader.ClientShaderProgram;
import net.stln.magitech.core.api.vfx.shader.ShaderRenderTypeRequest;
import net.stln.magitech.core.api.vfx.shader.ShaderUniformSet;
import net.stln.magitech.internal.render.shader.LodestoneClientShaderProgram;
import net.stln.magitech.internal.render.shader.LodestoneShaderRenderTypeFactory;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.StateShards;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;
import team.lodestar.lodestone.systems.rendering.LodestoneBufferWrapper;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeProvider;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.util.function.Function;

 /**
  * Inspectionの文字に使う歪み描画を担当します。
  * Owns distorted rendering for inspection text.
  */
public final class MachineInspectionDistortedTextRenderer {
    private static final float TEXT_DISTORTION_SPEED = 2400F;
    private static final float TEXT_DISTORTION_AMPLITUDE = 1.25F;
    private static final ClientShaderProgram VERTEX_DISTORTED_TEXT_SHADER = new LodestoneClientShaderProgram(
            Magitech.id("inspection_text"),
            DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP
    );
    private static final Function<GuiGraphics, LodestoneBufferWrapper> ADDITIVE_TEXT_BUFFER =
            Util.memoize(guiGraphics -> new LodestoneBufferWrapper(LodestoneRenderTypes.ADDITIVE_TEXT, guiGraphics.bufferSource()));

    private MachineInspectionDistortedTextRenderer() {
    }

    public static void registerShaders(RegisterShadersEvent event) {
        VERTEX_DISTORTED_TEXT_SHADER.register(event);
    }

    private static LodestoneRenderType createDistortedTextRenderType(RenderTypeToken token, float phaseOffset) {
        ShaderUniformSet uniforms = ShaderUniformSet.builder()
                .texture(token.getTexture(), false, false)
                .floatValue("Speed", TEXT_DISTORTION_SPEED)
                .floatValue("TimeOffset", phaseOffset)
                .floatValue("XFrequency", 0.10F)
                .floatValue("YFrequency", 0.08F)
                .floatValue("Amplitude", TEXT_DISTORTION_AMPLITUDE)
                .build();
        ShaderRenderTypeRequest request = ShaderRenderTypeRequest.builder("magitech_distorted_text", VERTEX_DISTORTED_TEXT_SHADER)
                .mode(VertexFormat.Mode.QUADS)
                .uniforms(uniforms)
                .transparency(StateShards.ADDITIVE_TRANSPARENCY)
                .depthTest(RenderStateShard.LEQUAL_DEPTH_TEST)
                .cull(RenderStateShard.CULL)
                .lightmap(RenderStateShard.LIGHTMAP)
                .writeMask(RenderStateShard.COLOR_WRITE)
                .build();
        return LodestoneShaderRenderTypeFactory.instance().getOrCreate(request);
    }

    private static LodestoneBufferWrapper distortedTextBuffer(GuiGraphics guiGraphics, float phaseOffset) {
        RenderTypeProvider provider = new RenderTypeProvider(
                token -> createDistortedTextRenderType(token, phaseOffset)
        );
        return new LodestoneBufferWrapper(provider, guiGraphics.bufferSource());
    }

    public static void draw(
            GuiGraphics guiGraphics,
            Minecraft minecraft,
            Component text,
            int x,
            int y,
            int color,
            int glowColor,
            int darkColor,
            int darkerColor,
            int baseAlpha,
            float animationPhase,
            float phaseOffset,
            float fadeAlpha
    ) {
        int fadedBaseAlpha = Mth.floor(baseAlpha * fadeAlpha);
        guiGraphics.drawString(minecraft.font, text, x, y, color + (fadedBaseAlpha << 24), false);

        float phase = animationPhase + phaseOffset;
        int alpha = Mth.floor(255.0F * fadeAlpha
                * (0.7F + Mth.abs(0.3F * Mth.sin((float) ((phase / 20.0F) % Math.TAU)))));
        int base = (alpha << 24) | glowColor;
        int dim = (base & 0xFFFFFF) | ((alpha / 3) << 24);
        int baseDark = (alpha << 24) | darkColor;
        int dimmer = (baseDark & 0xFFFFFF) | ((alpha / 4) << 24);
        int baseDarker = (alpha << 24) | darkerColor;
        int darkerDimmer = (baseDarker & 0xFFFFFF) | ((alpha / 4) << 24);
        String textValue = text.getString();
        ShaderInstance distortedShader = VERTEX_DISTORTED_TEXT_SHADER.shader().orElse(null);
        LodestoneBufferWrapper buffer = ADDITIVE_TEXT_BUFFER.apply(guiGraphics);
        var pose = guiGraphics.pose().last().pose();
        Font font = minecraft.font;
        RenderSystem.enableBlend();
        if (distortedShader != null) {
            buffer = distortedTextBuffer(guiGraphics, phaseOffset);
            font.drawInBatch(textValue, x, y, dim, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            guiGraphics.bufferSource().endBatch();
            VERTEX_DISTORTED_TEXT_SHADER.resetUniforms();

            buffer = distortedTextBuffer(guiGraphics, phaseOffset + 5000F);
            font.drawInBatch(textValue, x, y, dimmer, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            guiGraphics.bufferSource().endBatch();
            VERTEX_DISTORTED_TEXT_SHADER.resetUniforms();

            buffer = distortedTextBuffer(guiGraphics, phaseOffset + 10000F);
            font.drawInBatch(textValue, x, y, darkerDimmer, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            guiGraphics.bufferSource().endBatch();
            VERTEX_DISTORTED_TEXT_SHADER.resetUniforms();
        } else {
            float offsetMultiplier = Mth.sin((float) ((phase / 10.0F) % Math.TAU));
            float xOffset = 2.0F * offsetMultiplier;
            float yOffset = 1.0F * offsetMultiplier;
            font.drawInBatch(textValue, x + xOffset, y, dim, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            font.drawInBatch(textValue, x - xOffset, y, dimmer, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            font.drawInBatch(textValue, x, y + yOffset, dim, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
            font.drawInBatch(textValue, x, y - yOffset, dimmer, false, pose,
                    buffer, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
        }
        RenderSystem.defaultBlendFunc();
    }

}
