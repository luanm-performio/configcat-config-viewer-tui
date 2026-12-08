package dev.luan.configcat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dev.tamboui.annotations.bindings.OnAction;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.toolkit.Toolkit;
import dev.tamboui.toolkit.component.Component;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.element.StyledElement;
import dev.tamboui.toolkit.elements.ListElement;
import dev.tamboui.tui.bindings.Actions;
import dev.tamboui.tui.event.Event;

public class FlagListComponent extends Component<FlagListComponent> {

    private final ListElement<?> list = Toolkit.list().autoScroll();
    private List<Flag> flags;
    private Consumer<Flag> onToggle;

    public FlagListComponent() {
    }

    public FlagListComponent flags(List<Flag> flags) {
        this.flags = new ArrayList<>(flags);

        return this;
    }

    public FlagListComponent onToggle(Consumer<Flag> onToggle) {
        this.onToggle = onToggle;

        return this;
    }

    @OnAction(Actions.MOVE_DOWN)
    void moveDown(Event event) {
        list.selectNext(flags.size());
    }

    @OnAction(Actions.MOVE_UP)
    void moveUp(Event event) {
        list.selectPrevious();
    }

    @OnAction(Actions.SELECT)
    void toggle(Event event) {
        int selectedIndex = list.selected();

        if (selectedIndex >= 0 && selectedIndex < flags.size()) {
            Flag selectedFlag = flags.get(selectedIndex);
            onToggle.accept(selectedFlag);
        }
    }

    @Override
    protected Element render() {
        if (flags == null || flags.isEmpty()) {
            return Toolkit.text("No flags available").dim();
        }

        return list.data(flags, this::row)
            .title("Flags (" + flags.size() + ")")
            .rounded()
            .borderColor(isFocused() ? Color.CYAN : Color.GRAY);
    }

    private String label(Flag flag) {
        return flag.name() + ": " + (flag.enabled() ? "Enabled" : "Disabled");
    }

    private StyledElement<?> row(Flag flag) {
        var text = Toolkit.text(label(flag));

        return flag.isModified() ? text.green().bold() : text;
    }
}
