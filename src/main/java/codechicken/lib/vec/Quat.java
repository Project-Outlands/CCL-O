package codechicken.lib.vec;

import codechicken.lib.math.MathHelper;
import codechicken.lib.util.Copyable;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class Quat implements Copyable<Quat> {

    public double x;
    public double y;
    public double z;
    public double s;
    private static final ThreadLocal<org.joml.Vector3d> transformTemp = ThreadLocal.withInitial(org.joml.Vector3d::new);
    private final ThreadLocal<Quaterniond> quaternion = ThreadLocal.withInitial(Quaterniond::new);

    public Quat() {
        s = 1;
        x = 0;
        y = 0;
        z = 0;
    }

    public Quat(Quat quat) {
        set(quat);
    }

    public Quat(Quaterniondc quat) {
        set(quat);
    }

    public Quat(double d, double d1, double d2, double d3) {
        x = d1;
        y = d2;
        z = d3;
        s = d;
    }

    public Quat set(Quat quat) {
        x = quat.x;
        y = quat.y;
        z = quat.z;
        s = quat.s;

        return this;
    }

    public Quat set(double d, double d1, double d2, double d3) {
        x = d1;
        y = d2;
        z = d3;
        s = d;

        return this;
    }

    public Quat set(Quaterniondc quat) {
        quaternion.get().set(quat);
        return syncFromJoml();
    }

    private Quaterniond syncToJoml() {
        return quaternion.get().set(x, y, z, s);
    }

    private Quat syncFromJoml() {
        Quaterniond quaternion = this.quaternion.get();
        x = quaternion.x;
        y = quaternion.y;
        z = quaternion.z;
        s = quaternion.w;
        return this;
    }

    private static Quaterniond copyToJoml(Quat quat) {
        return new Quaterniond(quat.x, quat.y, quat.z, quat.s);
    }

    public static Quat aroundAxis(double ax, double ay, double az, double angle) {
        return new Quat().setAroundAxis(ax, ay, az, angle);
    }

    public static Quat aroundAxis(Vector3 axis, double angle) {
        return aroundAxis(axis.x, axis.y, axis.z, angle);
    }

    public Quat setAroundAxis(double ax, double ay, double az, double angle) {
        angle *= 0.5;
        double d4 = MathHelper.sin(angle);
        return set(MathHelper.cos(angle), ax * d4, ay * d4, az * d4);
    }

    public Quat setAroundAxis(Vector3 axis, double angle) {
        return setAroundAxis(axis.x, axis.y, axis.z, angle);
    }

    public Quat multiply(Quat quat) {
        syncToJoml().mul(copyToJoml(quat));
        return syncFromJoml();
    }

    public Quat rightMultiply(Quat quat) {
        syncToJoml().premul(copyToJoml(quat));
        return syncFromJoml();
    }

    public double mag() {
        return Math.sqrt(x * x + y * y + z * z + s * s);
    }

    public Quat normalize() {
        if (mag() != 0) {
            syncToJoml().normalize();
            syncFromJoml();
        }
        return this;
    }

    public Quat copy() {
        return new Quat(this);
    }

    public void rotate(Vector3 vec) {
        org.joml.Vector3d result = syncToJoml().transform(transformTemp.get().set(vec.x, vec.y, vec.z));
        vec.set(result.x, result.y, result.z);
    }

    public Quaterniond toQuaternionD() {
        return new Quaterniond(syncToJoml());
    }

    public Quaternionf toQuaternionF() {
        return new Quaternionf((float) x, (float) y, (float) z, (float) s);
    }

    public String toString() {
        MathContext cont = new MathContext(4, RoundingMode.HALF_UP);
        return "Quat(" + new BigDecimal(s, cont) + ", " + new BigDecimal(x, cont) + ", " + new BigDecimal(y, cont) + ", " + new BigDecimal(z, cont) + ")";
    }

    public Rotation rotation() {
        return new Rotation(this);
    }
}
