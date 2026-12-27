package totelumarpinades.registries.api;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Describes a server command whose arguments are separated by spaces. */
public final class CommandSpec {
    private static final Map<String, CommandSpec> ALL = new ConcurrentHashMap<>();

    /** One use of a command. */
    public interface Call {
        /** Name of the sender: a player, the console or a command block. */
        String sender();

        /** The player that ran it, or null. */
        PlayerRef player();

        /** The world it runs in: also the one of a command block, or the overworld for the console. */
        WorldRef world();

        List<String> args();

        void reply(String text);

        /** Shows a red error message. */
        void fail(String text);
    }

    @FunctionalInterface
    public interface Action {
        void run(Call call);
    }

    private final String name;
    private int permission = 2;
    private Action action;

    CommandSpec(String name) {
        if (!name.matches("[a-z][a-z0-9_-]*")) throw new IllegalArgumentException("Bad command name: " + name);
        this.name = name;
    }

    /** 0 is everybody and 4 the server owner. By default 2, like /give. */
    public CommandSpec permission(int level) {
        if (level < 0 || level > 4) throw new IllegalArgumentException("Permission must be 0-4: " + level);
        this.permission = level;
        return this;
    }

    /** Sets what the command does and registers it. */
    public void runs(Action action) {
        this.action = action;
        if (ALL.putIfAbsent(name, this) != null) throw new IllegalStateException("Command /" + name + " already exists");
    }

    public String name() { return name; }
    public int permission() { return permission; }
    public Action action() { return action; }

    /** Library use only. */
    public static Collection<CommandSpec> all() {
        return Collections.unmodifiableCollection(ALL.values());
    }

    /** Library use only. */
    public static List<String> split(String text) {
        String t = text.trim();
        return t.isEmpty() ? Collections.emptyList() : Arrays.asList(t.split("\\s+"));
    }
}