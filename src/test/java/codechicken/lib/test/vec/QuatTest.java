package codechicken.lib.test.vec;

import codechicken.lib.vec.Quat;
import codechicken.lib.vec.Vector3;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.junit.Test;

import static org.junit.Assert.*;

public class QuatTest {

    @Test
    public void agreesWithJomlMultiplicationOrders() {
        Quat left = new Quat(0.5, 0.1, -0.2, 0.3);
        Quat right = new Quat(-0.2, 0.4, 0.25, -0.1);
        assertQuaternionEquals(left.toQuaternionD().mul(right.toQuaternionD()), left.copy().multiply(right));
        assertQuaternionEquals(right.toQuaternionD().mul(left.toQuaternionD()), left.copy().rightMultiply(right));
    }

    @Test
    public void agreesWithJomlVectorRotationAndNormalization() {
        Quat quat = new Quat(0.5, 0.1, -0.2, 0.3);
        Vector3d vector = new Vector3d(2, -3, 4);
        Vector3d expected = quat.toQuaternionD().transform(new Vector3d(vector));
        assertEquals(expected.x, new Vector3(vector).rotate(quat).x, 1e-12);
        assertEquals(expected.y, new Vector3(vector).rotate(quat).y, 1e-12);
        assertEquals(expected.z, new Vector3(vector).rotate(quat).z, 1e-12);

        Quat normalized = quat.copy().normalize();
        Quaterniond joml = normalized.toQuaternionD();
        assertEquals(1, Math.sqrt(joml.x * joml.x + joml.y * joml.y + joml.z * joml.z + joml.w * joml.w), 1e-12);
        assertEquals(0, new Quat(0, 0, 0, 0).normalize().mag(), 0.0);
    }

    @Test
    public void convertsBetweenCclAndJomlWithoutAliasing() {
        Quaterniond source = new Quaterniond(0.1, 0.2, 0.3, 0.9);
        Quat converted = new Quat(source);
        assertEquals(source.x, converted.x, 0.0);
        assertEquals(source.y, converted.y, 0.0);
        assertEquals(source.z, converted.z, 0.0);
        assertEquals(source.w, converted.s, 0.0);

        Quaterniond copy = converted.toQuaternionD();
        converted.set(1, 0, 0, 0);
        assertEquals(0.1, copy.x, 0.0);
        assertEquals(0.2, copy.y, 0.0);
        assertEquals(0.3, copy.z, 0.0);
        assertEquals(0.9, copy.w, 0.0);
    }

    @Test
    public void vectorConversionsDoNotAlias() {
        Vector3d source = new Vector3d(1, 2, 3);
        Vector3 converted = new Vector3(source);
        assertEquals(1, converted.x, 0.0);
        assertEquals(2, converted.y, 0.0);
        assertEquals(3, converted.z, 0.0);
        source.set(4, 5, 6);
        assertEquals(1, converted.x, 0.0);

        Vector3d copy = converted.toJoml();
        converted.set(7, 8, 9);
        assertEquals(1, copy.x, 0.0);
        assertEquals(2, copy.y, 0.0);
        assertEquals(3, copy.z, 0.0);
    }

    private static void assertQuaternionEquals(Quaterniond expected, Quat actual) {
        assertEquals(expected.x, actual.x, 1e-12);
        assertEquals(expected.y, actual.y, 1e-12);
        assertEquals(expected.z, actual.z, 1e-12);
        assertEquals(expected.w, actual.s, 1e-12);
    }
}
