package dev.luan.configcat;

import java.nio.file.Path;
import java.util.function.Consumer;

import dev.tamboui.style.Color;
import dev.tamboui.toolkit.component.Component;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;

import static dev.tamboui.toolkit.Toolkit.dialog;
import static dev.tamboui.toolkit.Toolkit.text;
import static dev.tamboui.toolkit.Toolkit.textInput;

public class ConfigPathInputComponent extends Component<ConfigPathInputComponent> {

    private TextInputState state = new TextInputState();
    private Consumer<Path> onSubmit = path -> {};

    public ConfigPathInputComponent() {
    }

    public ConfigPathInputComponent onSubmit(Consumer<Path> onSubmit) {
        this.onSubmit = onSubmit;

        return this;
    }

    public void preFillPath(Path path) {
        state.setText(path.toString());
    }

    public void submit() {
        String pathText = state.text().trim();

        if (!pathText.isEmpty()) {
            Path configPath = Path.of(pathText);
            onSubmit.accept(configPath);
        }
    }

    @Override
    protected Element render() { 
        return dialog("Open config",
                textInput(state)
                    .id("config-path-input")
                    .rounded()
                    .placeholder("Enter config path...")
                    .onKeyEvent(this::handleKeyEvent)
                    .focusedBorderColor(Color.CYAN)
                    .onSubmit(this::submit),
                text("Ctrl-u clear path · Esc to cancel").dim())
            .rounded()
            .borderColor(Color.CYAN)
            .width(80);
    }

    private EventResult handleKeyEvent(KeyEvent event) { 
        if (event.hasCtrl() && event.isChar('u')) {
            state.clear();
            return EventResult.HANDLED;
        }

        return EventResult.UNHANDLED; 
    }
}
