package net.stln.magitech.content.block.debug;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.block_entity.PaletteTestBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class PaletteTestBakedModel extends BakedModelWrapper<BakedModel> {
    private final Map<ResourceLocation, TextureAtlasSprite> sprites;

    private PaletteTestBakedModel(BakedModel original, Map<ResourceLocation, TextureAtlasSprite> sprites) {
        super(original);
        this.sprites = Map.copyOf(sprites);
    }

    @SubscribeEvent
    public static void onBake(ModelEvent.ModifyBakingResult event) {
        var modelId = new ModelResourceLocation(Magitech.id("palette_test"), "");
        BakedModel original = event.getModels().get(modelId);
        if (original == null) return;
        Map<ResourceLocation, TextureAtlasSprite> sprites = new HashMap<>();
        for (ResourceLocation id : PaletteTestTextures.available()) {
            TextureAtlasSprite sprite = event.getTextureGetter().apply(new Material(InventoryMenu.BLOCK_ATLAS, id));
            if (sprite != null && sprite.contents().name().equals(id)) sprites.put(id, sprite);
        }
        event.getModels().put(modelId, new PaletteTestBakedModel(original, sprites));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, side, rand, data, renderType);
        ResourceLocation id = data.get(PaletteTestBlockEntity.TEXTURE);
        TextureAtlasSprite sprite = id == null ? null : sprites.get(id);
        if (sprite == null) return quads;
        return quads.stream().map(quad -> retexture(quad, sprite)).toList();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ResourceLocation id = data.get(PaletteTestBlockEntity.TEXTURE);
        TextureAtlasSprite sprite = id == null ? null : sprites.get(id);
        return sprite != null ? sprite : originalModel.getParticleIcon(data);
    }

    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite sprite) {
        // Preserve vanilla cube geometry, lighting and culling; replace only atlas UVs.
        // バニラの立方体形状・光源・面カリングを維持し、アトラスのUVだけ差し替える。
        int[] vertices = quad.getVertices().clone();
        TextureAtlasSprite source = quad.getSprite();
        int stride = vertices.length / FaceBakery.VERTEX_COUNT;
        for (int i = 0; i < FaceBakery.VERTEX_COUNT; i++) {
            int offset = i * stride + FaceBakery.UV_INDEX;
            float u = source.getUOffset(Float.intBitsToFloat(vertices[offset]));
            float v = source.getVOffset(Float.intBitsToFloat(vertices[offset + 1]));
            vertices[offset] = Float.floatToRawIntBits(sprite.getU(u));
            vertices[offset + 1] = Float.floatToRawIntBits(sprite.getV(v));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), sprite,
                quad.isShade(), quad.hasAmbientOcclusion());
    }
}
