package codechicken.lib.model.loader.blockstate;

import codechicken.lib.render.CCModelState;
import codechicken.lib.util.TransformUtils;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;

import java.util.EnumMap;
import java.util.Optional;

import static net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.*;

/** Untyped Forge blockstate transforms use block units, not vanilla display pixels. */
public class ForgeTransformFactory implements ITransformFactory {
    public static final ForgeTransformFactory INSTANCE = new ForgeTransformFactory();

    @Override
    public IModelState getModelState(JsonObject object) {
        // The Forge deserializer consumes keys, including those in nested camera objects.
        JsonObject base = object.deepCopy();
        EnumMap<TransformType, TRSRTransformation> cameras = new EnumMap<>(TransformType.class);
        camera(base, cameras, "thirdperson", THIRD_PERSON_RIGHT_HAND);
        camera(base, cameras, "thirdperson_righthand", THIRD_PERSON_RIGHT_HAND);
        camera(base, cameras, "thirdperson_lefthand", THIRD_PERSON_LEFT_HAND);
        camera(base, cameras, "firstperson", FIRST_PERSON_RIGHT_HAND);
        camera(base, cameras, "firstperson_righthand", FIRST_PERSON_RIGHT_HAND);
        camera(base, cameras, "firstperson_lefthand", FIRST_PERSON_LEFT_HAND);
        camera(base, cameras, "gui", GUI);
        camera(base, cameras, "head", HEAD);
        camera(base, cameras, "ground", GROUND);
        camera(base, cameras, "fixed", FIXED);
        TRSRTransformation transform = base.entrySet().isEmpty() ? TRSRTransformation.identity() : parse(base);
        return cameras.isEmpty() ? transform : new CCModelState(cameras, Optional.of(transform));
    }

    private static void camera(JsonObject base, EnumMap<TransformType, TRSRTransformation> cameras, String key, TransformType type) {
        JsonElement json = base.remove(key);
        if (json != null) cameras.put(type, parse(json));
    }

    private static TRSRTransformation parse(JsonElement json) {
        return TRSRTransformation.blockCenterToCorner(TransformUtils.GSON.fromJson(json, TRSRTransformation.class));
    }
}
