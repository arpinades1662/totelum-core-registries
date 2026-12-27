package totelumarpinades.registries.impl.client;

import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The keys as the later versions call them, without "key.keyboard.", and their numbers in 1.12.2. */
final class KeyNames {
    private static final Map<String, Integer> CODES = new HashMap<>();
    private static final Map<Integer, String> NAMES = new HashMap<>();

    static {
        for (char c = 'a'; c <= 'z'; c++) add(String.valueOf(c), Keyboard.getKeyIndex(String.valueOf(c).toUpperCase(Locale.ROOT)));
        for (int i = 0; i <= 9; i++) {
            add(String.valueOf(i), Keyboard.getKeyIndex(String.valueOf(i)));
            add("keypad." + i, Keyboard.getKeyIndex("NUMPAD" + i));
        }
        for (int i = 1; i <= 19; i++) add("f" + i, Keyboard.getKeyIndex("F" + i));
        add("keypad.add", Keyboard.KEY_ADD);
        add("keypad.subtract", Keyboard.KEY_SUBTRACT);
        add("keypad.multiply", Keyboard.KEY_MULTIPLY);
        add("keypad.divide", Keyboard.KEY_DIVIDE);
        add("keypad.decimal", Keyboard.KEY_DECIMAL);
        add("keypad.enter", Keyboard.KEY_NUMPADENTER);
        add("keypad.equal", Keyboard.KEY_NUMPADEQUALS);
        add("left", Keyboard.KEY_LEFT);
        add("right", Keyboard.KEY_RIGHT);
        add("up", Keyboard.KEY_UP);
        add("down", Keyboard.KEY_DOWN);
        add("page.up", Keyboard.KEY_PRIOR);
        add("page.down", Keyboard.KEY_NEXT);
        add("home", Keyboard.KEY_HOME);
        add("end", Keyboard.KEY_END);
        add("insert", Keyboard.KEY_INSERT);
        add("delete", Keyboard.KEY_DELETE);
        add("enter", Keyboard.KEY_RETURN);
        add("escape", Keyboard.KEY_ESCAPE);
        add("backspace", Keyboard.KEY_BACK);
        add("tab", Keyboard.KEY_TAB);
        add("space", Keyboard.KEY_SPACE);
        add("minus", Keyboard.KEY_MINUS);
        add("equal", Keyboard.KEY_EQUALS);
        add("left.bracket", Keyboard.KEY_LBRACKET);
        add("right.bracket", Keyboard.KEY_RBRACKET);
        add("backslash", Keyboard.KEY_BACKSLASH);
        add("semicolon", Keyboard.KEY_SEMICOLON);
        add("apostrophe", Keyboard.KEY_APOSTROPHE);
        add("grave.accent", Keyboard.KEY_GRAVE);
        add("comma", Keyboard.KEY_COMMA);
        add("period", Keyboard.KEY_PERIOD);
        add("slash", Keyboard.KEY_SLASH);
        add("caps.lock", Keyboard.KEY_CAPITAL);
        add("num.lock", Keyboard.KEY_NUMLOCK);
        add("scroll.lock", Keyboard.KEY_SCROLL);
        add("pause", Keyboard.KEY_PAUSE);
        add("print.screen", Keyboard.KEY_SYSRQ);
        add("menu", Keyboard.KEY_APPS);
        add("left.shift", Keyboard.KEY_LSHIFT);
        add("right.shift", Keyboard.KEY_RSHIFT);
        add("left.control", Keyboard.KEY_LCONTROL);
        add("right.control", Keyboard.KEY_RCONTROL);
        add("left.alt", Keyboard.KEY_LMENU);
        add("right.alt", Keyboard.KEY_RMENU);
        add("left.win", Keyboard.KEY_LMETA);
        add("right.win", Keyboard.KEY_RMETA);
    }

    private KeyNames() {
    }

    private static void add(String name, int code) {
        CODES.put(name, code);
        NAMES.put(code, name);
    }

    /** 0, which is no key at all, if 1.12.2 does not have it. */
    static int code(String name) {
        Integer known = CODES.get(name);
        return known != null ? known : Keyboard.getKeyIndex(name.toUpperCase(Locale.ROOT));
    }

    static String name(int code) {
        String known = NAMES.get(code);
        return known != null ? known : "unknown";
    }
}
