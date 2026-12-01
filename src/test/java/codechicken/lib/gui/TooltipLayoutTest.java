package codechicken.lib.gui;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TooltipLayoutTest {
    @Test
    public void clampsBothEdgesWithoutMovingAnOversizedTitleOffscreen() {
        assertEquals(6, TooltipLayout.top(-20, 8, 60));
        assertEquals(18, TooltipLayout.top(18, 20, 60));
        assertEquals(34, TooltipLayout.top(56, 20, 60));
        assertEquals(6, TooltipLayout.top(56, 94, 60));
    }
}
