package dev.luan.configcat;

import java.nio.file.Path;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public final class FileFlagWriter implements FlagWriter {

    private final JsonMapper jsonMapper = new JsonMapper();

    @Override
    public Result<Void> write(Path configPath, FeatureFlags featureFlags) {

        boolean isDirty = featureFlags.getFlags().stream()
                .anyMatch(Flag::isModified);

        if (!isDirty) {
            return Result.ok(null);
        }

        return Result.attempt(() -> {

            JsonNode root = jsonMapper.readTree(configPath.toFile());

            for (Flag flag : featureFlags.getFlags()) {
                if (flag.isModified()) {
                    JsonNode flagNode = root.get("f").get(flag.name()).path("v");

                    if (flagNode instanceof ObjectNode objectNode) {
                        objectNode.put("b", flag.enabled());
                    }
                }
            }

            writeJsonToFile(configPath, root);

            return null;
        });
    }

    private void writeJsonToFile(Path configPath, JsonNode root) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            mapper.writerWithDefaultPrettyPrinter().writeValue(configPath.toFile(), root);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write JSON to file: " + configPath, e);
        }
    }
}
