package totelumarpinades.registries.api;

import org.junit.jupiter.api.Test;
import totelumarpinades.registries.internal.Names;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiTest {
    @Test
    void entryWaitsForItsObject() {
        Entry<String> e = new Entry<>(RegistryIds.ITEM, "mod", "ruby");
        List<String> seen = new ArrayList<>();
        e.whenReady(seen::add);
        assertThrows(IllegalStateException.class, e::get);
        e.bind("object");
        e.whenReady(seen::add);
        assertEquals("object", e.get());
        assertEquals(Arrays.asList("object", "object"), seen);
        assertThrows(IllegalStateException.class, () -> e.bind("other"));
    }

    @Test
    void oneRefusalStopsTheEvent() {
        Event<Boolean> event = new Event<>();
        event.register(true);
        event.register(false);
        assertFalse(event.allows(b -> b));
    }

    @Test
    void channelsDeliverToTheirHandler() {
        List<String> got = new ArrayList<>();
        Channel.of("mod:a").onClient(r -> got.add(r.readString()));
        Channel.receiveOnClient(Channel.pack("mod:a", w -> w.writeString("hi"), 100));
        // Unknown channels are ignored: the other side may have more mods.
        Channel.receiveOnClient(Channel.pack("mod:unknown", w -> w.writeString("?"), 100));
        assertEquals(Collections.singletonList("hi"), got);
        assertThrows(IllegalArgumentException.class, () -> Channel.pack("mod:a", w -> w.writeBytes(new byte[200]), 100));
    }

    @Test
    void badNamesFailEarly() {
        assertThrows(IllegalArgumentException.class, () -> Names.checkPath("Ruby Ore"));
        assertThrows(IllegalArgumentException.class, () -> Names.checkModId("my-mod"));
        assertEquals("mod:ruby", Names.id("mod", "ruby"));
    }

    @Test
    void whatIsWornDoesNothingElse() {
        ModContext mod = Totelum.mod("mod");
        assertThrows(IllegalStateException.class, () -> mod.item("hat").wear(WearSlot.HEAD, 1, "").stackSize(16).register());
        assertThrows(IllegalStateException.class, () -> mod.item("hat").wear(WearSlot.HEAD, 1, "").onUse(p -> true).register());
        assertThrows(IllegalStateException.class, () -> mod.item("hat").wear(WearSlot.HEAD, 1, "").food(4, 0.3f).register());
    }

    @Test
    void commandArguments() {
        assertEquals(Collections.emptyList(), CommandSpec.split("  "));
        assertEquals(Arrays.asList("a", "b"), CommandSpec.split(" a   b "));
    }
}