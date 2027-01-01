package com.oliver.erydon.client.texturealias;

import static com.oliver.erydon.client.TestResourcePacks.info;
import static org.junit.jupiter.api.Assertions.*;

import net.minecraft.SharedConstants;
import net.minecraft.resource.DirectoryResourcePack;
import net.minecraft.resource.ResourcePackCompatibility;
import net.minecraft.resource.ResourcePackPosition;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.util.Identifier;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.HexFormat;

/** Read real pack metadata before resolving textures. Test one optional tier per stack. */
public final class CollectionArchiveLaunchProbe implements PreLaunchEntrypoint {
    // The description codec touches the item registry. Yarn needs Fabric's
    // runtime package access fixes when bootstrapping those registries.
    @Override public void onPreLaunch() {
        try {
            SharedConstants.createGameVersion();
            net.minecraft.Bootstrap.initialize();
            nativeAndCollectionProfiles();
            System.out.println("All selected Collection profiles and aliases verified.");
            System.exit(0);
        } catch (Throwable failure) {
            failure.printStackTrace();
            System.exit(1);
        }
    }

    private void nativeAndCollectionProfiles() throws IOException, NoSuchAlgorithmException {
        verify(Path.of(System.getProperty("erydon.nativeResources")), 16);
        for (int tier : new int[]{32, 64}) {
            String path = System.getenv("ERYDON_TILED_" + tier + "X_PACK");
            if (path != null && !path.isBlank()) verify(Path.of(path), tier);
        }
    }

    private void verify(Path path, int tier) throws IOException, NoSuchAlgorithmException {
        assertTrue(Files.exists(path), path::toString);
        String id = "file/" + path.getFileName();
        var profile = ResourcePackProfile.create(info(id), Files.isDirectory(path)
                        ? new DirectoryResourcePack.DirectoryBackedFactory(path)
                        : new ZipResourcePack.ZipBackedFactory(path),
                ResourceType.CLIENT_RESOURCES, new ResourcePackPosition(false, ResourcePackProfile.InsertionPosition.TOP, false));
        assertNotNull(profile, id);
        assertEquals(ResourcePackCompatibility.COMPATIBLE, profile.getCompatibility(), id);
        try (var pack = TextureAliasResourcePack.wrapFamilyNamespaces(profile.createResourcePack())) {
            if (tier == 16) return;
            var marker = CollectionResourcePackCompatibility.inspect(id, profile.getDescription().getString(), pack, 3);
            assertTrue(marker.compatible(), marker::toString);
            assertEquals(tier, marker.resolution().intValue());
            var sha = MessageDigest.getInstance("SHA-256");
            for (String namespace : TextureAliasResourcePack.FAMILY_NAMESPACES) {
                var manifest = TextureAliasManifest.load(pack, namespace);
                if (manifest == null) continue; // Physical fallback packs have no virtual aliases.
                assertEquals("unified-" + tier + "x", manifest.tier());
                var listed = new HashSet<Identifier>();
                pack.findResources(ResourceType.CLIENT_RESOURCES, namespace, "textures", (key, supplier) -> listed.add(key));
                for (String relative : manifest.aliases().keySet()) {
                    var key = Identifier.of(namespace, relative);
                    assertTrue(listed.contains(key), key::toString);
                    var supplier = pack.open(ResourceType.CLIENT_RESOURCES, key);
                    assertNotNull(supplier, key::toString);
                    try (var stream = supplier.get()) {
                        assertEquals(manifest.fileSha256(relative),
                                HexFormat.of().formatHex(sha.digest(stream.readAllBytes())), key::toString);
                    }
                }
            }
        }
    }
}
