package codechicken.lib.texture;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client callback for declaring sprites before each block atlas stitch. Does not register models or blocks. */
@FunctionalInterface
public interface IIconRegister {
    @SideOnly(Side.CLIENT)
    void registerIcons(TextureMap atlas);
}
