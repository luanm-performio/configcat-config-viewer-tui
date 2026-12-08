package dev.luan.configcat;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import dev.tamboui.style.Color;
import dev.tamboui.toolkit.app.ToolkitApp;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.TuiConfig;
import dev.tamboui.tui.error.ErrorAction;
import dev.tamboui.tui.event.KeyEvent;

import static dev.tamboui.toolkit.Toolkit.column;
import static dev.tamboui.toolkit.Toolkit.text;
import static dev.tamboui.toolkit.Toolkit.stack;
import static dev.tamboui.toolkit.Toolkit.dialog;

public class ConfigCatClientApp extends ToolkitApp {

    private FlagLoader flagLoader = new FileFlagLoader(new ConfigCatJsonParser());
    private FlagWriter flagWriter = new FileFlagWriter();
    private FeatureFlags featureFlags;
    private FlagListComponent flagListComponent = new FlagListComponent().id("flag-list").onToggle(this::toggleFlag);
    private FilterInputComponent filterInputComponent = new FilterInputComponent().id("filter-input");
    private ConfigPathInputComponent configPathInputComponent = new ConfigPathInputComponent().id("config-path-input").onSubmit(this::switchConfig);
    private List<Flag> flags;
    private Path configPath = Path.of(System.getProperty("user.dir") + "/config.json");
    private AlertState alertState = new AlertState();
    private boolean configPathInputOpen = false;

    @Override
    public void onStart() {
        switchConfig(configPath);
    }

    public static void main(String[] args) throws Exception {
        new ConfigCatClientApp().run();
    }

    @Override
    protected Element render() {
        flagListComponent.flags(featureFlags.filter(filterInputComponent.query()));
        Element layout = column(
                filterInputComponent.length(3),
                flagListComponent.fill(),
                text("Tab switch · ↑↓ move · Enter toggle · s sync changes · o change config.json path · Ctrl+C quit").dim().length(1))
                        .id("main")
                        .onKeyEvent(this::handleGlobalKeyEvent);

        Element screen = layout;

        if (configPathInputOpen) {
            screen = stack(screen, configPathInputComponent);
        }

        Optional<Alert> alert = alertState.getAlert();

        if (alert.isPresent()) {
            screen = stack(screen, alertDialog(alert.get()));
        }

        return screen;
    }

    private Element alertDialog(Alert alert) {
        Color color = alert.level() == Alert.Level.ERROR ? Color.RED : Color.GREEN;
        String title = alert.level() == Alert.Level.ERROR ? "Error" : "Info";

        return dialog(title,
                text(alert.message()),
                text("Esc to dismiss").dim())
                        .rounded()
                        .borderColor(color)
                        .width(60);
    }

    @Override
    protected TuiConfig configure() {

        return TuiConfig.builder()
                .errorHandler((error, context) -> {
                    System.err.println("Error occurred: " + error.message());
                    return ErrorAction.SUPPRESS;
                })
                .build();
    }

    private EventResult handleGlobalKeyEvent(KeyEvent event) {
        if (event.isQuit()) {
            quit();
            return EventResult.HANDLED;
        }

        if (event.isChar('s')) {
            syncChanges();
            return EventResult.HANDLED;
        }

        if (event.isChar('c')) {
            clearFilter();
            return EventResult.HANDLED;
        }

        if (event.isChar('o')) {
            openConfigPathDialog();
            return EventResult.HANDLED;
        }

        if (event.isCancel()) {
            if (configPathInputOpen) {
                closeConfigPathDialog();
            } else {
                alertState.dismiss();
            }
            return EventResult.HANDLED;
        }

        return EventResult.UNHANDLED;
    }

    private void openConfigPathDialog() {
        configPathInputComponent.preFillPath(configPath);
        configPathInputOpen = true;
        alertState.dismiss();
        runner().focusManager().setFocus(configPathInputComponent.id());
    }

    private void closeConfigPathDialog() {
        configPathInputOpen = false;
        runner().focusManager().setFocus(flagListComponent.id());
    }

    private void syncChanges() {
        switch (flagWriter.write(configPath, featureFlags)) {
            case Result.Ok(_) -> {
                alertState.setAlert(Alert.info("Changes saved successfully."));
                switchConfig(configPath);
            }
            case Result.Failure(var message) -> {
                alertState.setAlert(Alert.error("Error saving changes: " + message));
            }
        };
    }

    private void clearFilter() {
        filterInputComponent.clearFilter();
    }

    private void switchConfig(Path newConfigPath) {
        this.configPath = newConfigPath;
        this.flags = loadFlags(newConfigPath);
        featureFlags = new FeatureFlags(flags);
        flagListComponent.flags(flags);
        closeConfigPathDialog();
    }

    private List<Flag> loadFlags(Path configPath) {
        return switch (flagLoader.load(configPath)) {
            case Result.Ok(var flags) -> {
                yield flags;
            }
            case Result.Failure(var message) -> {
                alertState.setAlert(Alert.error("Error loading configuration: " + message));
                yield List.of();
            }
        };
    }

    private void toggleFlag(Flag flag) {
        featureFlags.toggle(flag);
    }
}
