package totelumarpinades.registries.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {
    @TempDir
    Path dir;

    @Test
    void writesDefaultsWithComments() throws IOException {
        Path f = dir.resolve("a/b.properties");
        Config c = new Config(f);
        Config.Value<Integer> power = c.integer("power", 5, 0, 10, "How strong");
        c.load();
        assertEquals(5, power.get());
        String text = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
        assertTrue(text.contains("# How strong (0 to 10)"));
        assertTrue(text.contains("power=5"));
    }

    @Test
    void keepsGoodValuesAndRepairsBadOnes() throws IOException {
        Path f = dir.resolve("c.properties");
        Files.write(f, "on=no\nsize=99\nname=C:\\\\juegos ñ\nspeed=NaN\n".getBytes(StandardCharsets.UTF_8));
        Config c = new Config(f);
        Config.Value<Boolean> on = c.bool("on", true, "On");
        Config.Value<Integer> size = c.integer("size", 3, 1, 8, "Size");
        Config.Value<String> name = c.text("name", "x", "Name");
        Config.Value<Double> speed = c.decimal("speed", 1.5, 0, 2, "Speed");
        c.load();
        assertTrue(on.get());
        assertEquals(8, size.get());
        assertEquals("C:\\juegos ñ", name.get());
        assertEquals(1.5, speed.get());

        on.set(false);
        c.save();
        c.load();
        assertFalse(on.get());
        assertEquals("C:\\juegos ñ", name.get());
    }

    @Test
    void leavesABrokenFileForThePlayerToMend() throws IOException {
        Path f = dir.resolve("e.properties");
        byte[] broken = "size=4\nfolder=C:\\users\\me\n".getBytes(StandardCharsets.UTF_8);
        Files.write(f, broken);
        Config c = new Config(f);
        Config.Value<Integer> size = c.integer("size", 3, 1, 8, "Size");
        Config.Value<String> folder = c.text("folder", "x", "Folder");
        c.load();
        assertEquals(4, size.get());
        assertEquals("x", folder.get());
        assertArrayEquals(broken, Files.readAllBytes(f));
    }

    @Test
    void readsFilesOfOldEditors() throws IOException {
        Path f = dir.resolve("f.properties");
        Files.write(f, "# Tamaño\nsize=4\n".getBytes(StandardCharsets.ISO_8859_1));
        Config c = new Config(f);
        Config.Value<Integer> size = c.integer("size", 3, 1, 8, "Size");
        c.load();
        assertEquals(4, size.get());
    }

    @Test
    void goesOnWhenItCannotWrite() throws IOException {
        Path notAFolder = dir.resolve("g");
        Files.write(notAFolder, new byte[0]);
        Config c = new Config(notAFolder.resolve("h.properties"));
        Config.Value<Integer> size = c.integer("size", 3, 1, 8, "Size");
        c.load();
        assertEquals(3, size.get());
    }
    @Test
    void rejectsRepeatedKeys() {
        Config c = new Config(dir.resolve("d.properties"));
        c.bool("a", true, "");
        assertThrows(IllegalArgumentException.class, () -> c.bool("a", true, ""));
    }
}