package codechicken.lib.model.loader.blockstate;

import codechicken.lib.render.CCModelState;
import com.google.gson.JsonObject;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.*;

/**
 * Created by covers1624 on 10/07/2017.
 */
public interface ITransformFactory {

    /**
     * Allows for custom deserialization of transforms through CCL's BlockState pipeline.
     *
     * @param object The JSONObject containing your data.
     * @return The composed IModelState.
     */
    IModelState getModelState(JsonObject object);

    /**
     * One Über method for de-serializing.
     */
    public interface IStandardTransformFactory extends ITransformFactory {

        @Override
        default IModelState getModelState(JsonObject object) {

            Map<TransformType, TRSRTransformation> map = new HashMap<>();

            TRSRTransformation thirdRh = load(this, object, THIRD_PERSON_RIGHT_HAND, "thirdperson_righthand");
            TRSRTransformation thirdLh = load(this, object, THIRD_PERSON_LEFT_HAND, "thirdperson_lefthand");
            if (!object.has("thirdperson_lefthand")) {
                thirdLh = thirdRh;
            }
            map.put(THIRD_PERSON_RIGHT_HAND, thirdRh);
            map.put(THIRD_PERSON_LEFT_HAND, thirdLh);

            TRSRTransformation firstRh = load(this, object, FIRST_PERSON_RIGHT_HAND, "firstperson_righthand");
            TRSRTransformation firstLh = load(this, object, FIRST_PERSON_LEFT_HAND, "firstperson_lefthand");
            if (!object.has("firstperson_lefthand")) {
                firstLh = firstRh;
            }
            map.put(FIRST_PERSON_RIGHT_HAND, firstRh);
            map.put(FIRST_PERSON_LEFT_HAND, firstLh);

            TRSRTransformation head = load(this, object, HEAD, "head");
            TRSRTransformation gui = load(this, object, GUI, "gui");
            TRSRTransformation ground = load(this, object, GROUND, "ground");
            TRSRTransformation fixed = load(this, object, FIXED, "fixed");

            map.put(HEAD, head);
            map.put(GUI, gui);
            map.put(GROUND, ground);
            map.put(FIXED, fixed);
            return new CCModelState(map);
        }

        /**
         * Called to deserialize the transform for a specific type.
         *
         * @param type   The type.
         * @param object The json object.
         * @return The TRSRTransformation.
         */
        TRSRTransformation getTransform(TransformType type, JsonObject object);

        static TRSRTransformation load(IStandardTransformFactory me, JsonObject object, TransformType type, String name) {
            if (object.has(name)) {
                return me.getTransform(type, object.getAsJsonObject(name));
            }
            return TRSRTransformation.identity();
        }
    }
}
