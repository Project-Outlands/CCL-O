package codechicken.lib.test.util;

import codechicken.lib.raytracer.DistanceRayTraceResult;
import codechicken.lib.util.LambdaUtils;
import codechicken.lib.vec.Vector3;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class CompatibilityApisTest {
    @Test
    public void copySnapshotsCoordinatesAndPreservesUserData() {
        Object info = new Object();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(1, 2, 3);
        DistanceRayTraceResult hit = new DistanceRayTraceResult(new Vector3(1, 2, 3), pos, EnumFacing.UP, info, 17);
        hit.subHit = 2;
        DistanceRayTraceResult copy = hit.copy();
        pos.setPos(0, 0, 0);
        hit.offsetHit(new BlockPos(4, 5, 6));
        assertEquals(new BlockPos(1, 2, 3), copy.getBlockPos());
        assertEquals(1, copy.hitVec.x, 0);
        assertEquals(17, copy.dist, 0);
        assertSame(info, copy.hitInfo);
        assertEquals(2, copy.subHit);
        assertEquals(EnumFacing.UP, copy.sideHit);
    }

    @Test
    public void allElementsPredicateShortCircuitsAndAcceptsEmptyInput() {
        AtomicInteger count = new AtomicInteger();
        assertFalse(LambdaUtils.forAll(List.of(1, 0, 2), n -> { count.incrementAndGet(); return n > 0; }));
        assertEquals(2, count.get());
        assertTrue(LambdaUtils.forAll(List.of(), ignored -> false));
        assertTrue(LambdaUtils.forEach(List.of(1, 2), n -> n > 0));
    }
}
