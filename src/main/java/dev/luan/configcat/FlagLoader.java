package dev.luan.configcat;

import java.nio.file.Path;
import java.util.List;

public interface FlagLoader {
    Result<List<Flag>> load(Path configPath);
}
