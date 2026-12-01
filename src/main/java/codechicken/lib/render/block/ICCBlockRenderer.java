package codechicken.lib.render.block;

import codechicken.lib.render.buffer.BakingVertexBuffer;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Created by covers1624 on 8/09/2016.
 */
public interface ICCBlockRenderer {

    /**
     * By default the registry bakes the normal geometry and maps its atlas UVs onto the crack sprite.
     * An override can emit different geometry, in which case it must provide UVs for the supplied sprite.
     *
     * @param world  World.
     * @param pos    Position.
     * @param state  Your state.
     * @param sprite The overriden sprite.
     * @param buffer The buffer.
     */
    @SideOnly (Side.CLIENT)
    default void handleRenderBlockDamage(IBlockAccess world, BlockPos pos, IBlockState state, TextureAtlasSprite sprite, BufferBuilder buffer) {
        if (!(buffer instanceof BakingVertexBuffer baker)) {
            throw new IllegalArgumentException("Automatic damage rendering requires the registry's baking buffer");
        }
        baker.setDamageSprite(sprite, true);
        renderBlock(world, pos, state, buffer);
    }

    /**
     * Called to render your block in world.
     * You MUST use the provided VertexBuffer.
     * THE BUFFER IS ALREADY DRAWING!
     * YOU MAY BE FIRED ON THE CHUNK BATCHING THREAD!
     *
     * @param world  World.
     * @param pos    Position.
     * @param state  Your state.
     * @param buffer The buffer.
     * @return If quads were added.
     */
    @SideOnly(Side.CLIENT)
    boolean renderBlock(IBlockAccess world, BlockPos pos, IBlockState state, BufferBuilder buffer);

    /**
     * Only ever called for Golems holding things, so don't really bother with it.
     *
     * @param state      State.
     * @param brightness Brightness.
     */
    @SideOnly(Side.CLIENT)
    void renderBrightness(IBlockState state, float brightness);

    /**
     * Register your textures.
     *
     * @param map The map!
     */
    @SideOnly(Side.CLIENT)
    @Deprecated //Implement IIconRegister
    void registerTextures(TextureMap map);
}
