package codechicken.lib.util;

import codechicken.lib.internal.CCLLog;
import codechicken.lib.math.MathHelper;
import codechicken.lib.model.loader.blockstate.ITransformFactory;
import codechicken.lib.model.loader.blockstate.ForgeTransformFactory;
import codechicken.lib.model.loader.blockstate.ITransformFactory.IStandardTransformFactory;
import codechicken.lib.render.CCModelState;
import codechicken.lib.vec.Matrix4;
import codechicken.lib.vec.Vector3;
import com.google.gson.*;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ForgeBlockStateV1.TRSRDeserializer;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.common.ModContainer;
import org.apache.logging.log4j.Level;

import javax.vecmath.Vector3f;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * Created by covers1624 on 5/16/2016.
 * This is mostly just extracted from the ForgeBlockStateV1.
 * Credits to Rain Warrior.
 * <p>
 * If you have an idea for another transform just make a pull request.
 */
public class TransformUtils {

    private static final TRSRTransformation flipX = new TRSRTransformation(null, null, new Vector3f(-1, 1, 1), null);

    public static final Gson GSON = new GsonBuilder().registerTypeAdapter(TRSRTransformation.class, TRSRDeserializer.INSTANCE).create();

    @Deprecated//This really doesnt need to exist, just adds complexity.
    private static Map<ResourceLocation, ITransformFactory> transformFactories = new HashMap<>();

    public static final CCModelState DEFAULT_BLOCK;
    public static final CCModelState DEFAULT_ITEM;
    public static final CCModelState DEFAULT_TOOL;
    public static final CCModelState DEFAULT_BOW;
    public static final CCModelState DEFAULT_HANDHELD_ROD;

    static {
        Map<TransformType, TRSRTransformation> map;
        TRSRTransformation thirdPerson;
        TRSRTransformation firstPerson;

        //@formatter:off
        map = new HashMap<>();
        thirdPerson =                                   create(0F,2.5F, 0F,75F, 45F, 0F,0.375F );
        map.put(TransformType.GUI,                      create(0F,  0F, 0F,30F,225F, 0F,0.625F));
        map.put(TransformType.GROUND,                   create(0F,  3F, 0F, 0F,  0F, 0F, 0.25F));
        map.put(TransformType.FIXED,                    create(0F,  0F, 0F, 0F,  0F, 0F,  0.5F));
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND,  thirdPerson);
        map.put(TransformType.THIRD_PERSON_LEFT_HAND,   thirdPerson);
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND,  create(0F, 0F, 0F, 0F, 45F, 0F, 0.4F));
        map.put(TransformType.FIRST_PERSON_LEFT_HAND,   create(0F, 0F, 0F, 0F, 225F, 0F, 0.4F));
        DEFAULT_BLOCK = new CCModelState(map);

        map = new HashMap<>();
        thirdPerson =                                    create(   0F,  3F,   1F, 0F,  0F, 0F, 0.55F);
        firstPerson =                                    create(1.13F,3.2F,1.13F, 0F,-90F,25F, 0.68F);
        map.put(TransformType.GROUND,                    create(   0F,  2F,   0F, 0F,  0F, 0F, 0.5F));
        map.put(TransformType.HEAD,                      create(   0F, 13F,   7F, 0F,180F, 0F,   1F));
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND,   thirdPerson);
        map.put(TransformType.THIRD_PERSON_LEFT_HAND,    thirdPerson);
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND,   firstPerson);
        map.put(TransformType.FIRST_PERSON_LEFT_HAND,    firstPerson);
        map.put(TransformType.FIXED,                     create(0F, 0F, 0F, 0F, 180F, 0F, 1F));
        DEFAULT_ITEM = new CCModelState(map);
        Map<TransformType, TRSRTransformation> generated = map;

        map = new HashMap<>(generated);
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND,  create(   0F,  4F, 0.5F, 0F,-90F, 55,0.85F));
        map.put(TransformType.THIRD_PERSON_LEFT_HAND,   create(   0F,  4F, 0.5F, 0F, 90F,-55,0.85F));
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND,  create(1.13F,3.2F,1.13F, 0F,-90F, 25,0.68F));
        map.put(TransformType.FIRST_PERSON_LEFT_HAND,   create(1.13F,3.2F,1.13F, 0F, 90F,-25,0.68F));
        DEFAULT_TOOL = new CCModelState(map);

        map = new HashMap<>(generated);
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND,  create(  -1F, -2F, 2.5F,-80F, 260F,-40F, 0.9F));
        map.put(TransformType.THIRD_PERSON_LEFT_HAND,   create(  -1F, -2F, 2.5F,-80F,-280F, 40F, 0.9F));
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND,  create(1.13F,3.2F,1.13F,  0F, -90F, 25F,0.68F));
        map.put(TransformType.FIRST_PERSON_LEFT_HAND,   create(1.13F,3.2F,1.13F,  0F,  90F,-25F,0.68F));
        DEFAULT_BOW = new CCModelState(map);

        map = new HashMap<>(generated);
        map.put(TransformType.THIRD_PERSON_RIGHT_HAND,  create(0F,  4F,2.5F, 0F, 90F, 55F,0.85F));
        map.put(TransformType.THIRD_PERSON_LEFT_HAND,   create(0F,  4F,2.5F, 0F,-90F,-55F,0.85F));
        map.put(TransformType.FIRST_PERSON_RIGHT_HAND,  create(0F,1.6F,0.8F, 0F, 90F, 25F,0.68F));
        map.put(TransformType.FIRST_PERSON_LEFT_HAND,   create(0F,1.6F,0.8F, 0F,-90F,-25F,0.68F));
        DEFAULT_HANDHELD_ROD = new CCModelState(map);
        //@formatter:on
        registerDefaultFactories();
    }

    /**
     * Creates a new TRSRTransformation.
     *
     * @param tx The x transform.
     * @param ty The y transform.
     * @param tz The z transform.
     * @param rx The x Axis rotation.
     * @param ry The y Axis rotation.
     * @param rz The z Axis rotation.
     * @param s  The scale.
     * @return The new TRSRTransformation.
     */
    public static TRSRTransformation create(float tx, float ty, float tz, float rx, float ry, float rz, float s) {
        return create(new Vector3f(tx / 16, ty / 16, tz / 16), new Vector3f(rx, ry, rz), new Vector3f(s, s, s));
    }

    /**
     * Creates a new TRSRTransformation.
     *
     * @param transform The transform.
     * @param rotation  The rotation.
     * @param scale     The scale.
     * @return The new TRSRTransformation.
     */
    public static TRSRTransformation create(Vector3 transform, Vector3 rotation, Vector3 scale) {
        return create(transform.vector3f(), rotation.vector3f(), scale.vector3f());
    }

    /**
     * Creates a new TRSRTransformation.
     *
     * @param transform The transform.
     * @param rotation  The rotation.
     * @param scale     The scale.
     * @return The new TRSRTransformation.
     */
    public static TRSRTransformation create(Vector3f transform, Vector3f rotation, Vector3f scale) {
        return TRSRTransformation.blockCenterToCorner(new TRSRTransformation(transform, TRSRTransformation.quatFromXYZDegrees(rotation), scale, null));
    }

    /**
     * Flips the transform for the left hand.
     *
     * @param transform The right hand transform.
     * @return The new left hand transform.
     */
    public static TRSRTransformation flipLeft(TRSRTransformation transform) {
        return TRSRTransformation.blockCenterToCorner(flipX.compose(TRSRTransformation.blockCornerToCenter(transform)).compose(flipX));
    }

    /**
     * Called from CCBlockStateLoader to load the transform factories for a specific mod container.
     *
     * @param mod        The mod.
     * @param transforms The JsonObject holding the transform factory data.
     */
    public static void loadTransformFactory(ModContainer mod, JsonObject transforms) {
        for (Entry<String, JsonElement> entry : transforms.entrySet()) {
            if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()) {
                String key = entry.getKey();
                String value = entry.getValue().getAsString();
                try {
                    Class<?> clazz = Class.forName(value);
                    if (ITransformFactory.class.isAssignableFrom(clazz)) {
                        registerTransformFactory(new ResourceLocation(mod.getModId(), key), (ITransformFactory) clazz.newInstance());
                    } else {
                        throw new JsonSyntaxException("Class '" + value + "' is not an instance of ITransformFactory");
                    }
                } catch (ClassNotFoundException e) {
                    throw new JsonSyntaxException("Could not find class: '" + value + "'!", e);
                } catch (InstantiationException | IllegalAccessException e) {
                    throw new JsonSyntaxException("Could not instantiate '" + value + "'!", e);
                }
            } else {
                throw new JsonParseException("transforms: Entry is expected to be a string and is not.. " + entry.getValue());
            }
        }
    }

    /**
     * Registers a transformation factory.
     *
     * @param type    The factory identifier.
     * @param factory The Factory instance.
     */
    @Deprecated//This really doesnt need to exist, just adds complexity.
    public static void registerTransformFactory(ResourceLocation type, ITransformFactory factory) {
        if (transformFactories.containsKey(type)) {
            CCLLog.big(Level.WARN, "Overriding already registered transform factory for type '%s', this may cause issues...", type);
        }
        transformFactories.put(type, factory);
    }

    /**
     * Retrieves a registered transformation factory.
     *
     * @param type The factory identifier.
     * @return The factory.
     */
    @Deprecated//This really doesnt need to exist, just adds complexity.
    public static ITransformFactory getTransformFactory(ResourceLocation type) {
        if (!transformFactories.containsKey(type)) {
            throw new IllegalArgumentException(String.format("Unable to get TransformFactory for unregistered type{%s}!", type));
        }
        return transformFactories.get(type);
    }

    @Deprecated//This really doesnt need to exist, just adds complexity.
    public static void registerDefaultFactories() {
        registerTransformFactory(new ResourceLocation("minecraft:default"), new IStandardTransformFactory() {

            @Override
            public TRSRTransformation getTransform(TransformType type, JsonObject object) {
                Vector3 rot = parseVec3(object, "rotation", Vector3.zero.copy());
                Vector3 trans = parseVec3(object, "translation", Vector3.zero.copy());
                trans.multiply(1D / 16D);
                trans.x = MathHelper.clip(trans.x, -5.0D, 5.0D);
                trans.y = MathHelper.clip(trans.y, -5.0D, 5.0D);
                trans.z = MathHelper.clip(trans.z, -5.0D, 5.0D);
                Vector3 scale = parseVec3(object, "scale", Vector3.one);
                scale.x = MathHelper.clip(scale.x, -4.0D, 4.0D);
                scale.y = MathHelper.clip(scale.y, -4.0D, 4.0D);
                scale.z = MathHelper.clip(scale.z, -4.0D, 4.0D);
                return create(trans, rot, scale);
            }

            private Vector3 parseVec3(JsonObject object, String key, Vector3 defaultValue) {
                if (object.has(key)) {
                    JsonArray array = JsonUtils.getJsonArray(object, key);
                    if (array.size() == 3) {
                        float[] floats = new float[3];
                        for (int i = 0; i < 3; i++) {
                            floats[i] = JsonUtils.getFloat(array.get(i), key + "[ " + i + " ]");
                        }
                        return new Vector3(floats);
                    }
                    throw new JsonParseException("Expected 3 " + key + " values, found: " + array.size());
                }
                return defaultValue;
            }
        });
    }

    /**
     * Reimplementation from ForgeBlockStateV1's variant Deserializer.
     *
     * @param json The Json that contains either ModelRotation x,y,TRSRTransforms or CCL defaults.
     * @return A IModelState.
     */
    public static Optional<IModelState> parseFromJson(JsonObject json) {
        Optional<IModelState> ret = Optional.empty();
        if (json.has("x") || json.has("y")) {
            int x = JsonUtils.getInt(json, "x", 0);
            int y = JsonUtils.getInt(json, "y", 0);
            ModelRotation rot = ModelRotation.getModelRotation(x, y);
            if (rot == null) {
                throw new JsonParseException("Invalid BlockModelRotation x: " + x + " y: " + y);
            }
            ret = Optional.of(new TRSRTransformation(rot));
        }
        if (json.has("display")) {
            IModelState cameras = getTransformFactory(new ResourceLocation("minecraft:default"))
                    .getModelState(JsonUtils.getJsonObject(json, "display"));
            Optional<IModelState> base = ret;
            ret = Optional.of(part -> part.isPresent() && part.get() instanceof TransformType
                    ? cameras.apply(part) : base.flatMap(rotation -> rotation.apply(part)));
        }
        if (json.has("transform")) {
            JsonElement transformElement = json.get("transform");
            if (transformElement.isJsonPrimitive() && transformElement.getAsJsonPrimitive().isString()) {
                String transform = transformElement.getAsString();
                switch (transform) {
                    case "identity":
                        ret = Optional.of(TRSRTransformation.identity());
                        break;
                    case "ccl:default-block":
                        ret = Optional.of(DEFAULT_BLOCK);
                        break;
                    case "ccl:default-item":
                        ret = Optional.of(DEFAULT_ITEM);
                        break;
                    case "ccl:default-tool":
                        ret = Optional.of(DEFAULT_TOOL);
                        break;
                    case "ccl:default-bow":
                        ret = Optional.of(DEFAULT_BOW);
                        break;
                    case "ccl:default-handheld-rod":
                        ret = Optional.of(DEFAULT_HANDHELD_ROD);
                        break;
                }
            } else if (!transformElement.isJsonObject()) {
                try {
                    TRSRTransformation base = GSON.fromJson(transformElement, TRSRTransformation.class);
                    ret = Optional.of(TRSRTransformation.blockCenterToCorner(base));
                } catch (JsonParseException e) {
                    throw new JsonParseException("transform: expected a string, object or valid base transformation, got: " + transformElement);
                }
            } else {
                JsonObject transform = transformElement.getAsJsonObject();
                if (transform.has("type")) {
                    JsonElement typeElement = transform.get("type");
                    if (typeElement.isJsonPrimitive() && typeElement.getAsJsonPrimitive().isString()) {
                        ResourceLocation type = new ResourceLocation(typeElement.getAsString());
                        try {
                            ITransformFactory factory = getTransformFactory(type);
                            ret = Optional.of(factory.getModelState(transform));
                        } catch (IllegalArgumentException e) {
                            throw new JsonParseException("Unregistered type!" + type, e);
                        }
                    } else {
                        throw new JsonParseException("type: expected as string but was not a string. got: " + typeElement);
                    }
                } else {
                    ret = Optional.of(ForgeTransformFactory.INSTANCE.getModelState(transform));
                }
            }
        }
        return ret;
    }

    public static TRSRTransformation fromMatrix4(Matrix4 matrix4) {
        return new TRSRTransformation(matrix4.toMatrix4f());
    }
}
