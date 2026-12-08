package dev.luan.configcat;

import java.util.ArrayList;
import java.util.List;

public final class FeatureFlags {

    private final List<Flag> flags;

    public FeatureFlags(List<Flag> flags) {
        this.flags = new ArrayList<>(flags);
    }

    public List<Flag> filter(String query) {
        return flags.stream()
                .filter(flag -> flag.name().toLowerCase().contains(query.toLowerCase()))
                .toList();
    }

    public void toggle(Flag flag) {
        int index = flags.indexOf(flag);

        if (index != -1) {
            flags.set(index, flag.toggle() );
        }
    }

    public List<Flag> getFlags() {
        return flags;
    }
}
