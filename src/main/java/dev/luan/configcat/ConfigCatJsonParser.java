package dev.luan.configcat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;

public final class ConfigCatJsonParser {

    public List<Flag> parse(JsonNode root) {
        List<Flag> flags = new ArrayList<>();
        JsonNode flagsNode = root.get("f");

        for (Map.Entry<String, JsonNode> entry : flagsNode.properties()) {
            String name = entry.getKey();
            boolean enabled = entry.getValue().at("/v/b").asBoolean();
            flags.add(new Flag(name, enabled));
        }

        return flags;
    }
}
