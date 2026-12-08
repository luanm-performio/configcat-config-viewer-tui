package dev.luan.configcat;

import dev.tamboui.style.Color;
import dev.tamboui.toolkit.Toolkit;
import dev.tamboui.toolkit.component.Component;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;

public class FilterInputComponent extends Component<FilterInputComponent> {

    private final TextInputState state = new TextInputState();

    public String query() {
        return state.text();
    }

    public void clearFilter() {
        state.clear();
    }

    @Override
    protected Element render() {
        return Toolkit.textInput(state)
                .id("filter-input")
                .title("Filter")
                .rounded()
                .focusedBorderColor(Color.CYAN)
                .placeholder("type to filter... Ctrl-u to clear")
                .onKeyEvent(this::handleKeyEvent);
    }

    private EventResult handleKeyEvent(KeyEvent event) { 
        if (event.hasCtrl() && event.isChar('u')) {
            clearFilter();
            return EventResult.HANDLED;
        }

        return EventResult.UNHANDLED; 
    }
}
