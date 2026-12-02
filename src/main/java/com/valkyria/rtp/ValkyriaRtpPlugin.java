package com.valkyria.rtp;
import java.nio.file.*;
import java.io.IOException;
public final class ValkyriaRtpPlugin extends com.mira.rtp.MiraRtpPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraRTP");
        Path marker = target.resolve(".legacy-migration-complete");
        try {
            if (!Files.exists(marker) && Files.isDirectory(legacy)) {
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) throw new IOException("Unexpected symbolic link in legacy data");
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
                Files.createDirectories(target);
                Files.writeString(marker, "Legacy migration complete\n", StandardOpenOption.CREATE_NEW);
            }
        } catch (IOException ex) {
            getLogger().severe("Legacy RTP migration failed: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        super.onEnable();
    }
}
