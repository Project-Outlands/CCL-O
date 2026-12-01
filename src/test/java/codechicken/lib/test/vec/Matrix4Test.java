package codechicken.lib.test.vec;

import codechicken.lib.vec.IrreversibleTransformationException;
import codechicken.lib.vec.Matrix4;
import org.junit.Test;

import static org.junit.Assert.*;

public class Matrix4Test {

    private void assertInverse(Matrix4 matrix) {
        Matrix4 original = matrix.copy();
        Matrix4 inverse = (Matrix4) matrix.inverse();
        assertNotSame(matrix, inverse);
        assertEquals(original, matrix);
        double[] identity = new Matrix4().toArrayD();
        assertArrayEquals(identity, matrix.copy().multiply(inverse).toArrayD(), 1e-12);
        assertArrayEquals(identity, inverse.copy().multiply(matrix).toArrayD(), 1e-12);
    }

    @Test
    public void invertsAffineScaleShearReflectionAndTranslation() {
        assertInverse(new Matrix4(0, 2, 1, 4, 3, 1, 0, -7, 0, 0, 5, 8, 0, 0, 0, 1));
    }

    @Test
    public void invertsProjectiveTransform() {
        assertInverse(new Matrix4(2, 0, 0, 3, 0, 3, 0, 0, 0, 0, 0, 4, 0, 0, -1, 0));
    }

    @Test
    public void rejectsSingularAffineAndProjectiveTransforms() {
        for (Matrix4 singular : new Matrix4[] {new Matrix4().scale(1, 0, 1), new Matrix4(new double[16])}) {
            assertSame(singular, assertThrows(IrreversibleTransformationException.class, singular::inverse).t);
        }
    }
}
