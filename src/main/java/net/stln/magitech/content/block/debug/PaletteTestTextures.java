package net.stln.magitech.content.block.debug;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.stln.magitech.Magitech;
import net.stln.magitech.data.DataAttachmentInit;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public final class PaletteTestTextures {
    public static final String SPRITE_DIRECTORY = "block/palette_test";
    public static final String RESOURCE_DIRECTORY = "textures/" + SPRITE_DIRECTORY;
    public static final ResourceLocation FALLBACK = ResourceLocation.withDefaultNamespace("block/stone");
    private static final String DEVELOPMENT_PROPERTY = "magitech.paletteTestResources";

    private PaletteTestTextures() {}

    // Only the dedicated source directory is exposed during development.
    // 開発環境で公開するのは専用のソースフォルダだけに限定する。
    @Nullable
    public static Path developmentRoot() {
        if (FMLEnvironment.production) return null;
        String root = System.getProperty(DEVELOPMENT_PROPERTY);
        Path path = root != null && !root.isBlank()
                ? Path.of(root)
                : Path.of("..", "src", "main", "resources");
        path = path.toAbsolutePath().normalize();
        return Files.isDirectory(path.resolve("assets").resolve(Magitech.MOD_ID)) ? path : null;
    }

    public static List<ResourceLocation> available() {
        Path root = developmentRoot();
        Path directory = root == null
                ? ModList.get().getModContainerById(Magitech.MOD_ID).orElseThrow()
                    .getModInfo().getOwningFile().getFile().findResource("assets", Magitech.MOD_ID, RESOURCE_DIRECTORY)
                : root.resolve("assets").resolve(Magitech.MOD_ID).resolve(RESOURCE_DIRECTORY);
        return scan(directory);
    }

    public static List<ResourceLocation> scan(Path directory) {
        if (!Files.isDirectory(directory)) return List.of();
        try (var paths = Files.walk(directory)) {
            return paths.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                    .map(path -> directory.relativize(path).toString().replace('\\', '/'))
                    .filter(path -> path.endsWith(".png"))
                    .map(path -> ResourceLocation.tryBuild(Magitech.MOD_ID,
                            SPRITE_DIRECTORY + "/" + path.substring(0, path.length() - 4)))
                    .filter(java.util.Objects::nonNull)
                    .sorted(Comparator.comparing(ResourceLocation::getPath))
                    .toList();
        } catch (IOException exception) {
            Magitech.LOGGER.warn("Unable to scan palette test textures", exception);
            return List.of();
        }
    }

    public static ResourceLocation validTexture(@Nullable ResourceLocation texture) {
        return texture != null && (texture.equals(FALLBACK)
                || (texture.getNamespace().equals(Magitech.MOD_ID)
                && texture.getPath().startsWith(SPRITE_DIRECTORY + "/"))) ? texture : FALLBACK;
    }

    public static ResourceLocation choose(List<ResourceLocation> available, @Nullable ResourceLocation current, boolean advance) {
        if (available.isEmpty()) return FALLBACK;
        int index = current == null ? -1 : available.indexOf(current);
        if (index < 0) return available.getFirst();
        return available.get(advance ? (index + 1) % available.size() : index);
    }

    public static ResourceLocation forPlacement(@Nullable Player player) {
        List<ResourceLocation> textures = available();
        ResourceLocation current = player == null ? null :
                ResourceLocation.tryParse(player.getData(DataAttachmentInit.PALETTE_TEST_SELECTION.get()));
        ResourceLocation chosen = choose(textures, current, false);
        if (player != null) player.setData(DataAttachmentInit.PALETTE_TEST_SELECTION.get(), chosen.toString());
        return chosen;
    }

    public static void cycle(Player player) {
        List<ResourceLocation> textures = available();
        if (textures.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.magitech.palette_test.empty"), true);
            return;
        }
        ResourceLocation current = ResourceLocation.tryParse(player.getData(DataAttachmentInit.PALETTE_TEST_SELECTION.get()));
        ResourceLocation next = choose(textures, current, true);
        player.setData(DataAttachmentInit.PALETTE_TEST_SELECTION.get(), next.toString());
        player.displayClientMessage(Component.translatable("message.magitech.palette_test.selected",
                next.getPath().substring(SPRITE_DIRECTORY.length() + 1) + ".png",
                textures.indexOf(next) + 1, textures.size()), true);
    }
}
