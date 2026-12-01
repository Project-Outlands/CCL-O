package codechicken.lib.raytracer;

import codechicken.lib.vec.Vector3;
import codechicken.lib.util.Copyable;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;

public class DistanceRayTraceResult extends RayTraceResult implements Comparable<DistanceRayTraceResult>, Copyable<DistanceRayTraceResult> {

    /**
     * The square distance from the start of the raytrace.
     */
    public double dist;

    public DistanceRayTraceResult(Entity entity, Vector3 hit, Object data, double dist) {
        super(entity, hit.vec3());
        setData(data);
        this.dist = dist;
    }

    public DistanceRayTraceResult(Vector3 hit, EnumFacing side, Object data, double dist) {
        super(hit.vec3(), side);
        this.dist = dist;
        setData(data);
    }

    public DistanceRayTraceResult(Vector3 hit, BlockPos pos, EnumFacing side, Object data, double dist) {
        super(hit.vec3(), side, pos);
        setData(data);
        this.dist = dist;
    }

    public void setData(Object data) {
        if (data instanceof Integer) {
            subHit = (Integer) data;
        }
        hitInfo = data;
    }

    public void offsetHit(BlockPos pos) {
        hitVec = hitVec.add(pos.getX(), pos.getY(), pos.getZ());
    }

    private DistanceRayTraceResult(DistanceRayTraceResult source) {
        super(source.typeOfHit, source.hitVec, source.sideHit, source.getBlockPos() == null ? null : source.getBlockPos().toImmutable());
        entityHit = source.entityHit;
        subHit = source.subHit;
        hitInfo = source.hitInfo;
        dist = source.dist;
    }

    /** Copy the hit coordinates, block position and distance; the entity and caller-owned hitInfo stay shared. */
    @Override
    public DistanceRayTraceResult copy() {
        return new DistanceRayTraceResult(this);
    }

    @Override
    public int compareTo(DistanceRayTraceResult o) {
        return dist == o.dist ? 0 : dist < o.dist ? -1 : 1;
    }

    @Override
    public String toString() {
        return super.toString().replace("}", "") + ", subHit=" + subHit + ", sqDist: " + dist + "}";
    }
}
