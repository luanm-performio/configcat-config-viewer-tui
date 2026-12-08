package dev.luan.configcat;

public record Flag(String name, boolean enabled, boolean loadedEnabled) { 
    public Flag(String name, boolean enabled) {
        this(name, enabled, enabled);
    }

    public Flag toggle() {
        return new Flag(name, !enabled, loadedEnabled);
    }

    public boolean isModified() {
        return enabled != loadedEnabled;
    }
}
