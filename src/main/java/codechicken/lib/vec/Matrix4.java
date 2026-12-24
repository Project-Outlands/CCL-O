package codechicken.lib.vec;

import codechicken.lib.util.Copyable;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

import javax.vecmath.Matrix4f;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;

public class Matrix4 extends Transformation implements Copyable<Matrix4> {

    private static FloatBuffer glBuf = ByteBuffer.allocateDirect(16 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private static final ThreadLocal<Vector3d> transformTemp = ThreadLocal.withInitial(Vector3d::new);
    private final ThreadLocal<Matrix4d> matrix = ThreadLocal.withInitial(Matrix4d::new);

    //m<row><column>
    public double m00, m01, m02, m03, m10, m11, m12, m13, m20, m21, m22, m23, m30, m31, m32, m33;

    public Matrix4() {
        setIdentity();
    }

    public Matrix4(double d00, double d01, double d02, double d03, double d10, double d11, double d12, double d13, double d20, double d21, double d22, double d23, double d30, double d31, double d32, double d33) {
        m00 = d00;
        m01 = d01;
        m02 = d02;
        m03 = d03;
        m10 = d10;
        m11 = d11;
        m12 = d12;
        m13 = d13;
        m20 = d20;
        m21 = d21;
        m22 = d22;
        m23 = d23;
        m30 = d30;
        m31 = d31;
        m32 = d32;
        m33 = d33;
    }

    public Matrix4(Matrix4 mat) {
        set(mat);
    }

    public Matrix4(float[] matrix) {
        set(matrix);
    }

    public Matrix4(double[] matrix) {
        set(matrix);
    }

    public Matrix4(FloatBuffer buffer) {
        set(buffer);
    }

    public Matrix4(DoubleBuffer buffer) {
        set(buffer);
    }

    public Matrix4(Matrix4f mat) {
        set(mat);
    }

    public Matrix4(javax.vecmath.Matrix4d mat) {
        set(mat);
    }

    public Matrix4(Matrix4dc mat) {
        set(mat);
    }

    public Matrix4 setIdentity() {
        matrix.get().identity();
        return syncFromJoml();
    }

    private Matrix4d syncToJoml() {
        // JOML stores column-major matrices; the public CCL fields are named row-by-column.
        return matrix.get().set(m00, m10, m20, m30,
                m01, m11, m21, m31,
                m02, m12, m22, m32,
                m03, m13, m23, m33);
    }

    private Matrix4 syncFromJoml() {
        Matrix4d matrix = this.matrix.get();
        m00 = matrix.m00();
        m01 = matrix.m10();
        m02 = matrix.m20();
        m03 = matrix.m30();
        m10 = matrix.m01();
        m11 = matrix.m11();
        m12 = matrix.m21();
        m13 = matrix.m31();
        m20 = matrix.m02();
        m21 = matrix.m12();
        m22 = matrix.m22();
        m23 = matrix.m32();
        m30 = matrix.m03();
        m31 = matrix.m13();
        m32 = matrix.m23();
        m33 = matrix.m33();
        return this;
    }

    private static Matrix4d copyToJoml(Matrix4 mat) {
        return new Matrix4d(mat.m00, mat.m10, mat.m20, mat.m30,
                mat.m01, mat.m11, mat.m21, mat.m31,
                mat.m02, mat.m12, mat.m22, mat.m32,
                mat.m03, mat.m13, mat.m23, mat.m33);
    }

    //region Translate, Scale, Transpose.
    public Matrix4 translate(Vector3 vec) {
        return translate(vec.x, vec.y, vec.z);
    }

    public Matrix4 translate(double x, double y, double z) {
        syncToJoml().translate(x, y, z);
        return syncFromJoml();
    }

    public Matrix4 scale(Vector3 vec) {
        return scale(vec.x, vec.y, vec.z);
    }

    public Matrix4 scale(double scale) {
        return scale(scale, scale, scale);
    }

    public Matrix4 scale(double x, double y, double z) {
        syncToJoml().scale(x, y, z);
        return syncFromJoml();
    }

    public Matrix4 transpose() {
        syncToJoml().transpose();
        return syncFromJoml();
    }
    //endregion

    //region Rotate
    public Matrix4 rotate(double angle, Vector3 axis) {
        syncToJoml().rotate(angle, axis.x, axis.y, axis.z);
        return syncFromJoml();
    }

    public Matrix4 rotate(Rotation rotation) {
        rotation.apply(this);
        return this;
    }
    //endregion

    //region Multiply
    public Matrix4 leftMultiply(Matrix4 mat) {
        syncToJoml().mulLocal(copyToJoml(mat));
        return syncFromJoml();
    }

    public Matrix4 multiply(Matrix4 mat) {
        syncToJoml().mul(copyToJoml(mat));
        return syncFromJoml();
    }

    //endregion

    //region Set
    public Matrix4 set(Matrix4 mat) {
        m00 = mat.m00;
        m01 = mat.m01;
        m02 = mat.m02;
        m03 = mat.m03;
        m10 = mat.m10;
        m11 = mat.m11;
        m12 = mat.m12;
        m13 = mat.m13;
        m20 = mat.m20;
        m21 = mat.m21;
        m22 = mat.m22;
        m23 = mat.m23;
        m30 = mat.m30;
        m31 = mat.m31;
        m32 = mat.m32;
        m33 = mat.m33;

        return this;
    }

    public Matrix4 set(float[] matrix) {

        m00 = matrix[0];
        m01 = matrix[1];
        m02 = matrix[2];
        m03 = matrix[3];
        m10 = matrix[4];
        m11 = matrix[5];
        m12 = matrix[6];
        m13 = matrix[7];
        m20 = matrix[8];
        m21 = matrix[9];
        m22 = matrix[10];
        m23 = matrix[11];
        m30 = matrix[12];
        m31 = matrix[13];
        m32 = matrix[14];
        m33 = matrix[15];

        return this;
    }

    public Matrix4 set(double[] matrix) {

        m00 = matrix[0];
        m01 = matrix[1];
        m02 = matrix[2];
        m03 = matrix[3];
        m10 = matrix[4];
        m11 = matrix[5];
        m12 = matrix[6];
        m13 = matrix[7];
        m20 = matrix[8];
        m21 = matrix[9];
        m22 = matrix[10];
        m23 = matrix[11];
        m30 = matrix[12];
        m31 = matrix[13];
        m32 = matrix[14];
        m33 = matrix[15];

        return this;
    }

    public Matrix4 set(FloatBuffer buffer) {

        m00 = buffer.get();
        m01 = buffer.get();
        m02 = buffer.get();
        m03 = buffer.get();
        m10 = buffer.get();
        m11 = buffer.get();
        m12 = buffer.get();
        m13 = buffer.get();
        m20 = buffer.get();
        m21 = buffer.get();
        m22 = buffer.get();
        m23 = buffer.get();
        m30 = buffer.get();
        m31 = buffer.get();
        m32 = buffer.get();
        m33 = buffer.get();

        return this;
    }

    public Matrix4 set(DoubleBuffer buffer) {

        m00 = buffer.get();
        m01 = buffer.get();
        m02 = buffer.get();
        m03 = buffer.get();
        m10 = buffer.get();
        m11 = buffer.get();
        m12 = buffer.get();
        m13 = buffer.get();
        m20 = buffer.get();
        m21 = buffer.get();
        m22 = buffer.get();
        m23 = buffer.get();
        m30 = buffer.get();
        m31 = buffer.get();
        m32 = buffer.get();
        m33 = buffer.get();

        return this;
    }

    public Matrix4 set(Matrix4f mat) {

        m00 = mat.m00;
        m01 = mat.m01;
        m02 = mat.m02;
        m03 = mat.m03;
        m10 = mat.m10;
        m11 = mat.m11;
        m12 = mat.m12;
        m13 = mat.m13;
        m20 = mat.m20;
        m21 = mat.m21;
        m22 = mat.m22;
        m23 = mat.m23;
        m30 = mat.m30;
        m31 = mat.m31;
        m32 = mat.m32;
        m33 = mat.m33;

        return this;
    }

    public Matrix4 set(javax.vecmath.Matrix4d mat) {
        m00 = mat.m00;
        m01 = mat.m01;
        m02 = mat.m02;
        m03 = mat.m03;
        m10 = mat.m10;
        m11 = mat.m11;
        m12 = mat.m12;
        m13 = mat.m13;
        m20 = mat.m20;
        m21 = mat.m21;
        m22 = mat.m22;
        m23 = mat.m23;
        m30 = mat.m30;
        m31 = mat.m31;
        m32 = mat.m32;
        m33 = mat.m33;
        return this;
    }

    public Matrix4 set(Matrix4dc mat) {
        matrix.get().set(mat);
        return syncFromJoml();
    }

    //endregion

    public Matrix4 copy() {
        return new Matrix4(this);
    }

    public float[] toArrayF() {

        float[] matrix = new float[16];
        matrix[0] = (float) m00;
        matrix[1] = (float) m01;
        matrix[2] = (float) m02;
        matrix[3] = (float) m03;
        matrix[4] = (float) m10;
        matrix[5] = (float) m11;
        matrix[6] = (float) m12;
        matrix[7] = (float) m13;
        matrix[8] = (float) m20;
        matrix[9] = (float) m21;
        matrix[10] = (float) m22;
        matrix[11] = (float) m23;
        matrix[12] = (float) m30;
        matrix[13] = (float) m31;
        matrix[14] = (float) m32;
        matrix[15] = (float) m33;

        return matrix;
    }

    public double[] toArrayD() {

        double[] matrix = new double[16];
        matrix[0] = m00;
        matrix[1] = m01;
        matrix[2] = m02;
        matrix[3] = m03;
        matrix[4] = m10;
        matrix[5] = m11;
        matrix[6] = m12;
        matrix[7] = m13;
        matrix[8] = m20;
        matrix[9] = m21;
        matrix[10] = m22;
        matrix[11] = m23;
        matrix[12] = m30;
        matrix[13] = m31;
        matrix[14] = m32;
        matrix[15] = m33;

        return matrix;
    }

    public FloatBuffer toFloatBuffer() {
        FloatBuffer buff = ByteBuffer.allocateDirect(16 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        syncToJoml().get(buff);
        return buff;
    }

    public DoubleBuffer toDoubleBuffer() {
        DoubleBuffer buff = ByteBuffer.allocateDirect(16 * 8).order(ByteOrder.nativeOrder()).asDoubleBuffer();
        syncToJoml().get(buff);
        return buff;
    }

    public Matrix4f toMatrix4f() {
        return new Matrix4f(toArrayF());
    }

    public javax.vecmath.Matrix4d toMatrix4d() {
        return new javax.vecmath.Matrix4d(toArrayD());
    }

    public Matrix4d toJoml() {
        return new Matrix4d(syncToJoml());
    }

    @Override
    public void apply(Matrix4 mat) {
        mat.multiply(this);
    }

    @Override
    public void apply(Vector3 vec) {
        Vector3d result = syncToJoml().transformPosition(transformTemp.get().set(vec.x, vec.y, vec.z));
        vec.set(result.x, result.y, result.z);
    }

    @Override
    public void applyN(Vector3 vec) {
        Vector3d result = syncToJoml().transformDirection(transformTemp.get().set(vec.x, vec.y, vec.z)).normalize();
        vec.set(result.x, result.y, result.z);
    }

    public Matrix4 apply(Transformation t) {
        t.apply(this);
        return this;
    }

    @Override
    @SideOnly (Side.CLIENT)
    public void glApply() {
        glBuf.clear();
        syncToJoml().get(glBuf);
        GlStateManager.multMatrix(glBuf);
    }

    @Override
    public Transformation inverse() {
        Matrix4d source = syncToJoml();
        if (source.determinant() == 0.0) {
            throw new IrreversibleTransformationException(this);
        }
        return new Matrix4(new Matrix4d(source).invert());
    }

    @Override
    public int hashCode() {
        long bits = 1L;
        bits = 31L * bits + Double.doubleToLongBits(m00);
        bits = 31L * bits + Double.doubleToLongBits(m01);
        bits = 31L * bits + Double.doubleToLongBits(m02);
        bits = 31L * bits + Double.doubleToLongBits(m03);
        bits = 31L * bits + Double.doubleToLongBits(m10);
        bits = 31L * bits + Double.doubleToLongBits(m11);
        bits = 31L * bits + Double.doubleToLongBits(m12);
        bits = 31L * bits + Double.doubleToLongBits(m13);
        bits = 31L * bits + Double.doubleToLongBits(m20);
        bits = 31L * bits + Double.doubleToLongBits(m21);
        bits = 31L * bits + Double.doubleToLongBits(m22);
        bits = 31L * bits + Double.doubleToLongBits(m23);
        bits = 31L * bits + Double.doubleToLongBits(m30);
        bits = 31L * bits + Double.doubleToLongBits(m31);
        bits = 31L * bits + Double.doubleToLongBits(m32);
        bits = 31L * bits + Double.doubleToLongBits(m33);
        return (int) (bits ^ (bits >> 32));
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Matrix4) {
            Matrix4 other = (Matrix4) obj;
            //@formatter:off
			return     this.m00 == other.m00 && this.m01 == other.m01 && this.m02 == other.m02 && this.m03 == other.m03
					&& this.m10 == other.m10 && this.m11 == other.m11 && this.m12 == other.m12 && this.m13 == other.m13
					&& this.m20 == other.m20 && this.m21 == other.m21 && this.m22 == other.m22 && this.m23 == other.m23
					&& this.m30 == other.m30 && this.m31 == other.m31 && this.m32 == other.m32 && this.m33 == other.m33;
			//@formatter:on
        }
        return false;
    }

    @Override
    public String toString() {
        //@formatter:off
        MathContext cont = new MathContext(4, RoundingMode.HALF_UP);
        return "[" + new BigDecimal(m00, cont) + "," + new BigDecimal(m01, cont) + "," + new BigDecimal(m02, cont) + "," + new BigDecimal(m03, cont) + "]\n" +
               "[" + new BigDecimal(m10, cont) + "," + new BigDecimal(m11, cont) + "," + new BigDecimal(m12, cont) + "," + new BigDecimal(m13, cont) + "]\n" +
               "[" + new BigDecimal(m20, cont) + "," + new BigDecimal(m21, cont) + "," + new BigDecimal(m22, cont) + "," + new BigDecimal(m23, cont) + "]\n" +
               "[" + new BigDecimal(m30, cont) + "," + new BigDecimal(m31, cont) + "," + new BigDecimal(m32, cont) + "," + new BigDecimal(m33, cont) + "]";
        //@formatter:on
    }
}
