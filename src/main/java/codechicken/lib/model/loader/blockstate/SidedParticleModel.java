package codechicken.lib.model.loader.blockstate;

import codechicken.lib.model.forgemodel.WrappedIModel;
import codechicken.lib.render.particle.IModelParticleProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.common.model.IModelState;

import java.util.*;
import java.util.function.Function;

/** CCL blockstate texture slots particle_down through particle_east override the ordinary hit sprites. */
final class SidedParticleModel extends WrappedIModel {
    private final Map<EnumFacing, ResourceLocation> particles;

    private SidedParticleModel(IModel original, Map<EnumFacing, ResourceLocation> particles) {
        super(original);
        this.particles = particles;
    }

    static IModel wrap(IModel original, Map<String, String> textures, String domain) {
        Map<EnumFacing, ResourceLocation> faces = new EnumMap<>(EnumFacing.class);
        for (EnumFacing side : EnumFacing.values()) {
            String name = textures.get("particle_" + side.getName());
            if (name != null && !name.isEmpty()) {
                faces.put(side, name.contains(":") ? new ResourceLocation(name) : new ResourceLocation(domain, name));
            }
        }
        return faces.isEmpty() ? original : new SidedParticleModel(original, faces);
    }

    @Override
    public Collection<ResourceLocation> getTextures() {
        Set<ResourceLocation> result = new LinkedHashSet<>(super.getTextures());
        result.addAll(particles.values());
        return result;
    }

    @Override
    public IBakedModel bake(IModelState state, VertexFormat format, Function<ResourceLocation, TextureAtlasSprite> getter) {
        Map<EnumFacing, TextureAtlasSprite> sprites = new EnumMap<>(EnumFacing.class);
        particles.forEach((face, id) -> sprites.put(face, getter.apply(id)));
        return new Baked(super.bake(state, format, getter), sprites);
    }

    private static class Baked extends BakedModelWrapper<IBakedModel> implements IModelParticleProvider {
        private final Map<EnumFacing, TextureAtlasSprite> sprites;

        Baked(IBakedModel original, Map<EnumFacing, TextureAtlasSprite> sprites) {
            super(original);
            this.sprites = sprites;
        }

        @Override
        public Set<TextureAtlasSprite> getHitEffects(RayTraceResult hit, IBlockState state, IBlockAccess world, BlockPos pos) {
            TextureAtlasSprite sprite = sprites.get(hit.sideHit);
            if (sprite != null) return Set.of(sprite);
            return originalModel instanceof IModelParticleProvider provider ? provider.getHitEffects(hit, state, world, pos)
                    : fallback();
        }

        @Override
        public Set<TextureAtlasSprite> getDestroyEffects(IBlockState state, IBlockAccess world, BlockPos pos) {
            Set<TextureAtlasSprite> result = new LinkedHashSet<>(sprites.values());
            if (sprites.size() < 6) {
                if (originalModel instanceof IModelParticleProvider provider) result.addAll(provider.getDestroyEffects(state, world, pos));
                else result.addAll(fallback());
            }
            return result;
        }

        private Set<TextureAtlasSprite> fallback() {
            TextureAtlasSprite sprite = originalModel.getParticleTexture();
            return sprite == null ? Set.of() : Set.of(sprite);
        }
    }
}
