package totelumarpinades.registries.api;

import totelumarpinades.registries.internal.Bridge;
import totelumarpinades.registries.internal.Names;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Describes a creative tab. Its title is the translation key "itemGroup.&lt;mod id&gt;.&lt;name&gt;".
 *
 * <p>Register the tab before the items that use it.
 */
public final class TabSpec {
    private static final Map<String, List<Entry<Object>>> CONTENT = new ConcurrentHashMap<>();

    private final String modId;
    private final String name;
    private Entry<?> icon;

    TabSpec(ModContext mod, String name) {
        this.modId = mod.id();
        this.name = Names.checkPath(name);
    }

    /** Item shown on the tab. By default, the first one it contains. */
    public TabSpec icon(Entry<?> item) {
        this.icon = item;
        return this;
    }

    public TabSpec register() {
        Bridge.get().createTab(this);
        return this;
    }

    static void add(String modId, String tab, Entry<Object> item) {
        content(modId, tab).add(item);
    }

    private static List<Entry<Object>> content(String modId, String tab) {
        return CONTENT.computeIfAbsent(Names.id(modId, tab), k -> new ArrayList<>());
    }

    public String modId() { return modId; }
    public String name() { return name; }
    public String id() { return modId + ":" + name; }
    public String titleKey() { return "itemGroup." + modId + "." + name; }

    /** Items of the tab, in registration order. */
    public List<Entry<Object>> items() {
        return content(modId, name);
    }

    /** The icon item, or null if the tab is empty. */
    public Object iconItem() {
        if (icon != null) return icon.get();
        return items().isEmpty() ? null : items().get(0).get();
    }
}