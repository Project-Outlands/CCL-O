package codechicken.lib.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConstructorMappingTest {
    private static int calls;
    public static class Mapped implements Runnable {
        public Mapped() { calls++; }
        public void run() {}
    }

    @Test
    public void checksTargetBeforeConstructorInvocation() throws Exception {
        calls = 0;
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ReflectionManager.construct(Mapped.class, "()V", Number.class));
        assertTrue(error.getMessage().contains(Mapped.class.getName()));
        assertTrue(error.getMessage().contains(Number.class.getName()));
        assertEquals(0, calls);
        assertTrue(ReflectionManager.construct(Mapped.class, "()V", Runnable.class) instanceof Mapped);
        assertEquals(1, calls);
    }
}
