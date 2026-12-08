package dev.luan.configcat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import tools.jackson.databind.json.JsonMapper;

public final class FileFlagLoader implements FlagLoader {

    private final ConfigCatJsonParser parser;
    private final JsonMapper jsonMapper;

    public FileFlagLoader(ConfigCatJsonParser parser) {
        this.parser = parser;
        this.jsonMapper = new JsonMapper();
    }

    @Override
    public Result<List<Flag>> load(Path configPath) {
        if (Files.notExists(configPath)) {
            return Result.failure("Configuration file not found: " + configPath);
        }

        return Result.attempt(() -> parser.parse(jsonMapper.readTree(configPath.toFile())));
    }
}

