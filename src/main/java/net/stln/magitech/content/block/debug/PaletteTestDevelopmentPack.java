package net.stln.magitech.content.block.debug;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.stln.magitech.Magitech;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class PaletteTestDevelopmentPack {
    private PaletteTestDevelopmentPack() {}

    @SubscribeEvent
    public static void addPack(AddPackFindersEvent event) {
        Path root = PaletteTestTextures.developmentRoot();
        if (root == null || event.getPackType() != PackType.CLIENT_RESOURCES) return;

        Component title = Component.literal("Magitech palette test source");
        var location = new PackLocationInfo("magitech_palette_test_source", title, PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
            @Override
            public PathPackResources openPrimary(PackLocationInfo info) {
                return new FilteredPalettePack(info, root);
            }

            @Override
            public PathPackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return openPrimary(info);
            }
        };
        var metadata = new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), true);
        Pack pack = new Pack(location, supplier, metadata, new PackSelectionConfig(true, Pack.Position.TOP, true));
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    private static final class FilteredPalettePack extends PathPackResources {
        private FilteredPalettePack(PackLocationInfo location, Path root) {
            super(location, root);
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return type == PackType.CLIENT_RESOURCES ? Set.of(Magitech.MOD_ID) : Set.of();
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getRootResource(String... elements) {
            return null;
        }

        @Nullable
        @Override
        public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
            return type == PackType.CLIENT_RESOURCES && id.getNamespace().equals(Magitech.MOD_ID)
                    && id.getPath().startsWith(PaletteTestTextures.RESOURCE_DIRECTORY + "/")
                    ? super.getResource(type, id) : null;
        }

        @Override
        public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
            if (type != PackType.CLIENT_RESOURCES || !namespace.equals(Magitech.MOD_ID)) return;
            String directory = PaletteTestTextures.RESOURCE_DIRECTORY;
            // Intersect the requested prefix with the debug folder, never list unrelated resources.
            // 要求された接頭辞とデバッグ用フォルダの共通範囲だけを列挙する。
            if (path.equals(directory) || path.startsWith(directory + "/")) {
                super.listResources(type, namespace, path, output);
            } else if (path.isEmpty() || directory.startsWith(path + "/")) {
                super.listResources(type, namespace, directory, output);
            }
        }
    }
}
