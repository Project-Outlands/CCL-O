package codechicken.lib.model.loader.blockstate;

import com.google.gson.*;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;

import java.util.*;

/** A compiled CCL variant with vanilla item overrides, in resource-pack declaration order. */
final class PredicateVariants extends VariantList {
    final List<ItemOverride> rules;

    PredicateVariants(List<Variant> geometry, List<ItemOverride> rules) {
        super(geometry);
        this.rules = rules;
    }

    static List<ItemOverride> parse(JsonObject json) {
        List<ItemOverride> result = new ArrayList<>();
        for (JsonElement entry : JsonUtils.getJsonArray(json, "overrides")) {
            JsonObject rule = JsonUtils.getJsonObject(entry, "override");
            String model = JsonUtils.getString(rule, "model");
            ResourceLocation target = rule.has("variant") ? new ModelResourceLocation(model, JsonUtils.getString(rule, "variant"))
                    : model.contains("#") ? new ModelResourceLocation(model) : new ResourceLocation(model);
            Map<ResourceLocation, Float> thresholds = new LinkedHashMap<>();
            JsonUtils.getJsonObject(rule, "predicate").entrySet().forEach(e -> thresholds.put(
                    new ResourceLocation(e.getKey()), JsonUtils.getFloat(e.getValue(), e.getKey())));
            result.add(new ItemOverride(target, thresholds));
        }
        return List.copyOf(result);
    }

    static IBakedModel decorate(IBakedModel model, List<ItemOverride> rules) {
        if (rules.isEmpty()) return model;
        ItemOverrideList overrides = new ItemOverrideList(rules) {
            @Override
            public IBakedModel handleItemState(IBakedModel original, net.minecraft.item.ItemStack stack,
                    net.minecraft.world.World world, net.minecraft.entity.EntityLivingBase entity) {
                ResourceLocation match = stack.isEmpty() ? null : applyOverride(stack, world, entity);
                if (match == null) {
                    IBakedModel fallback = model.getOverrides().handleItemState(model, stack, world, entity);
                    return fallback == model ? original : fallback;
                }
                return net.minecraft.client.Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager()
                        .getModel(ModelLoader.getInventoryVariant(match.toString()));
            }
        };
        return new SidedParticleModel.Baked(model, Map.of()) {
            @Override
            public ItemOverrideList getOverrides() { return overrides; }
        };
    }
}
