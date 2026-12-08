package dev.luan.configcat;

import java.nio.file.Path;

public interface FlagWriter {
    Result<Void> write(Path configPath, FeatureFlags featureFlags);
}
