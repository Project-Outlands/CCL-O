package codechicken.lib.render.block;

import codechicken.lib.model.bakedmodels.ModelProperties;
import codechicken.lib.model.bakedmodels.PerspectiveAwareBakedModel;
import codechicken.lib.reflect.ObfMapping;
import codechicken.lib.reflect.ReflectionManager;
import codechicken.lib.render.buffer.BakingVertexBuffer;
import codechicken.lib.texture.TextureUtils;
import codechicken.lib.texture.IIconRegister;
import com.google.common.collect.ImmutableList;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockModelRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registering a renderer also subscribes its IIconRegister to atlas stitching; do not subscribe it twice.
 * The renderer owns sprite declarations. Model and block registration remain the mod's responsibility.
 * Created by covers1624 on 8/09/2016.
 */
public class BlockRenderingRegistry {

    private static final Map<EnumBlockRenderType, ICCBlockRenderer> blockRendererList = new HashMap<>();
    private static final ImmutableList<EnumBlockRenderType> vanillaRenderTypes = ImmutableList.copyOf(EnumBlockRenderType.values());

    private static boolean initialized = false;

    @SideOnly (Side.CLIENT)
    public static void init() {
        if (!initialized) {
            Minecraft mc = Minecraft.getMinecraft();
            BlockRendererDispatcher parentDispatcher = mc.getBlockRendererDispatcher();
            CCBlockRendererDispatcher newDispatcher = new CCBlockRendererDispatcher(parentDispatcher, mc.getBlockColors());

            ObfMapping mapping = new ObfMapping("net/minecraft/client/Minecraft", "field_175618_aM");
            ReflectionManager.setField(mapping, mc, newDispatcher);

            TextureUtils.registerAtlasSprites(newDispatcher);

            initialized = true;
        }
    }

    /**
     * Used to create a new EnumBlockRenderType, make sure you return this on both client and server.
     *
     * @param name The name for the enum.
     * @return The new enum.
     */
    public static EnumBlockRenderType createRenderType(String name) {
        return EnumHelper.addEnum(EnumBlockRenderType.class, name, new Class[0]);
    }

    @SideOnly (Side.CLIENT)
    public static boolean canHandle(EnumBlockRenderType type) {
        return blockRendererList.containsKey(type);
    }

    @SideOnly (Side.CLIENT)
    public static void registerRenderer(EnumBlockRenderType type, ICCBlockRenderer renderer) {
        if (vanillaRenderTypes.contains(type)) {
            throw new IllegalArgumentException("Invalid EnumBlockRenderType! " + type.name());
        }
        if (blockRendererList.containsKey(type)) {
            throw new IllegalArgumentException("Unable to register duplicate render type!" + type.name());
        }
        blockRendererList.put(type, renderer);
        if (renderer instanceof IIconRegister) {
            TextureUtils.registerAtlasSprites((IIconRegister) renderer);
        }
    }

    @SideOnly (Side.CLIENT)
    static void renderBlockDamage(IBlockAccess world, BlockPos pos, IBlockState state, TextureAtlasSprite sprite) {
        ICCBlockRenderer renderer = blockRendererList.get(state.getRenderType());
        if (renderer != null) {
            state = state.getActualState(world, pos);
            BufferBuilder parent = Tessellator.getInstance().getBuffer();
            List<BakedQuad> damage = bakeDamage(renderer, world, pos, state, sprite, parent.getVertexFormat());
            if (damage.isEmpty()) return;
            BlockModelRenderer modelRenderer = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelRenderer();
            modelRenderer.renderModel(world, new PerspectiveAwareBakedModel(damage, ModelProperties.PerspectiveProperties.DEFAULT_BLOCK), state, pos, parent, true);
        }
    }

    @SideOnly(Side.CLIENT)
    static List<BakedQuad> bakeDamage(ICCBlockRenderer renderer, IBlockAccess world, BlockPos pos, IBlockState state,
                                      TextureAtlasSprite sprite, VertexFormat format) {
        BakingVertexBuffer buffer = BakingVertexBuffer.create();
        buffer.begin(7, format);
        buffer.setTranslation(-pos.getX(), -pos.getY(), -pos.getZ());
        buffer.setDamageSprite(sprite, false);
        try {
            renderer.handleRenderBlockDamage(world, pos, state, sprite, buffer);
        } finally {
            buffer.setTranslation(0, 0, 0);
            if (buffer.isDrawing) buffer.finishDrawing();
        }
        return buffer.getVertexCount() == 0 ? List.of() : buffer.bake();
    }

    @SideOnly (Side.CLIENT)
    static boolean renderBlock(IBlockAccess world, BlockPos pos, IBlockState state, BufferBuilder buffer) {
        ICCBlockRenderer renderer = blockRendererList.get(state.getRenderType());
        return renderer != null && renderer.renderBlock(world, pos, state, buffer);
    }

    @SideOnly (Side.CLIENT)
    static void renderBlockBrightness(IBlockState state, float brightness) {
        ICCBlockRenderer renderer = blockRendererList.get(state.getRenderType());
        if (renderer != null) {
            renderer.renderBrightness(state, brightness);
        }
    }

    @Deprecated
    @SideOnly (Side.CLIENT)
    static void registerTextures(TextureMap map) {
        for (ICCBlockRenderer renderer : blockRendererList.values()) {
            renderer.registerTextures(map);
        }
    }
}
