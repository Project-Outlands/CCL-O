package codechicken.lib.test.vec;

import codechicken.lib.vec.IrreversibleTransformationException;
import codechicken.lib.vec.Matrix4;
import codechicken.lib.vec.Vector3;
import org.joml.Matrix4d;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.util.stream.IntStream;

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

    @Test
    public void agreesWithJomlForAffineOperations() {
        Matrix4 left = new Matrix4(1, 2, 3, 4, 0, 1, 4, 2, 5, 6, 0, 1, 0, 0, 0, 1);
        Matrix4 right = new Matrix4(2, 0, 1, -3, 1, 3, 0, 2, 0, 1, 2, 4, 0, 0, 0, 1);
        assertJomlEquals(left.toJoml().mul(right.toJoml()), left.copy().multiply(right));
        assertJomlEquals(right.toJoml().mul(left.toJoml()), left.copy().leftMultiply(right));
        assertJomlEquals(left.toJoml().translate(2, -3, 4), left.copy().translate(2, -3, 4));
        assertJomlEquals(left.toJoml().scale(2, 3, 4), left.copy().scale(2, 3, 4));
        assertJomlEquals(left.toJoml().transpose(), left.copy().transpose());
        assertJomlEquals(left.toJoml().rotate(0.37, 0, 1, 0), left.copy().rotate(0.37, new Vector3(0, 1, 0)));
    }

    @Test
    public void preservesArrayAndBufferConventions() {
        Matrix4 matrix = new Matrix4(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16);
        assertEquals(matrix, new Matrix4(matrix.toArrayD()));
        assertArrayEquals(matrix.toArrayD(), new Matrix4(matrix.toArrayF()).toArrayD(), 0.0);
        assertEquals(matrix, new Matrix4(matrix.toJoml()));
        assertEquals(matrix, new Matrix4(matrix.toMatrix4d()));
        assertEquals(matrix, new Matrix4(matrix.toMatrix4f()));

        FloatBuffer rowMajor = ByteBuffer.allocateDirect(16 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        rowMajor.put(matrix.toArrayF()).flip();
        assertEquals(matrix, new Matrix4(rowMajor));
        assertEquals(16, rowMajor.position());

        FloatBuffer columnMajor = matrix.toFloatBuffer();
        assertEquals(0, columnMajor.position());
        assertEquals(16, columnMajor.limit());
        float[] expectedFloats = matrix.toJoml().get(new float[16]);
        float[] actualFloats = new float[16];
        columnMajor.get(actualFloats);
        assertArrayEquals(expectedFloats, actualFloats, 0.0F);

        DoubleBuffer columnMajorDoubles = matrix.toDoubleBuffer();
        assertEquals(0, columnMajorDoubles.position());
        assertEquals(16, columnMajorDoubles.limit());
        double[] expectedDoubles = matrix.toJoml().get(new double[16]);
        double[] actualDoubles = new double[16];
        columnMajorDoubles.get(actualDoubles);
        assertArrayEquals(expectedDoubles, actualDoubles, 0.0);
    }

    @Test
    public void observesDirectPublicFieldMutation() {
        Matrix4 matrix = new Matrix4();
        matrix.m00 = 7;
        matrix.m03 = 11;
        assertEquals(7, matrix.toJoml().m00(), 0.0);
        assertEquals(11, matrix.toJoml().m30(), 0.0);
        assertEquals(new Vector3(18, 2, 3), new Vector3(1, 2, 3).apply(matrix));
    }

    @Test
    public void supportsConcurrentReadsThroughTheJomlAdapter() {
        Matrix4 matrix = new Matrix4(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 0, 0, 0, 1);
        IntStream.range(0, 1000).parallel().forEach(i ->
                assertEquals(new Vector3(10, 26, 42), new Vector3(1, 1, 1).apply(matrix)));
    }

    private static void assertJomlEquals(Matrix4d expected, Matrix4 actual) {
        assertEquals(expected.m00(), actual.m00, 1e-12);
        assertEquals(expected.m10(), actual.m01, 1e-12);
        assertEquals(expected.m20(), actual.m02, 1e-12);
        assertEquals(expected.m30(), actual.m03, 1e-12);
        assertEquals(expected.m01(), actual.m10, 1e-12);
        assertEquals(expected.m11(), actual.m11, 1e-12);
        assertEquals(expected.m21(), actual.m12, 1e-12);
        assertEquals(expected.m31(), actual.m13, 1e-12);
        assertEquals(expected.m02(), actual.m20, 1e-12);
        assertEquals(expected.m12(), actual.m21, 1e-12);
        assertEquals(expected.m22(), actual.m22, 1e-12);
        assertEquals(expected.m32(), actual.m23, 1e-12);
        assertEquals(expected.m03(), actual.m30, 1e-12);
        assertEquals(expected.m13(), actual.m31, 1e-12);
        assertEquals(expected.m23(), actual.m32, 1e-12);
        assertEquals(expected.m33(), actual.m33, 1e-12);
    }
}
