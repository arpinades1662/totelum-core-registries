package totelumarpinades.registries.internal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BackstageTest {
    @AfterEach
    void leaveItAsItWas() {
        Backstage.stage(Runnable::run);
    }

    /** As the game does with what is waiting when the player leaves a world. */
    @Test
    void whatIsThrownAwayIsAskedAgainAndDoneOnce() throws InterruptedException {
        List<Runnable> asked = new ArrayList<>();
        AtomicInteger done = new AtomicInteger();
        Backstage.stage(r -> {
            asked.add(r);
            if (asked.size() > 1) asked.forEach(Runnable::run);
        });
        Backstage.onStage(done::incrementAndGet);
        assertEquals(2, asked.size());
        assertEquals(1, done.get());
    }
}
