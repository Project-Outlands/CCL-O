package codechicken.lib.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

/**
 * Created by covers1624 on 30/10/2016.
 * Supplies the stitched block-atlas sprite for each face of a block's item model. The bakery calls
 * this for all six faces with the rendered stack; return a missing sprite for an unsupported variant.
 */
public interface IItemBlockTextureProvider {

    TextureAtlasSprite getTexture(EnumFacing side, ItemStack stack);

}
