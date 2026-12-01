# CodeChickenLib TODO

CodeChickenLib `1.12.x` / `3.3.7` TODO summary. The inventory covers 51 TODO markers in active source code and 1 deferred marker in `archive/`; TODOs emitted by external runtime logs are excluded.  

### High Priority / Functional

- [x] Implement `Matrix4.inverse()`; singular transforms still throw `IrreversibleTransformationException`.
  - [x] Invert the linear part separately for affine transforms. `Matrix4Test` checks both multiplication orders and singular inputs.
- [x] Restore the `CCModelBase` and `CCModelRenderer` buffer-rendering implementations.
  - [x] Bind the supplied `BufferBuilder` through `CCRenderState`.
  - [x] Append to an active batch; finish and submit the supplied buffer only when starting a batch here.
  - [x] `ModelBufferTest` checks both entry points, emitted geometry and preservation of the caller's batch.
- [x] Complete vanilla `display` parsing in `TransformUtils.parseFromJson()`.
  - [x] Match vanilla pixel units, clamping and camera fallback; `TransformParserTest` compares against Minecraft's model parser.
  - [x] Preserve `x`/`y`, named presets and legacy Forge hand transforms. Item presets inherit the generated model's head and fixed views.
  - [x] Extract untyped Forge JSON parsing into `ForgeTransformFactory` without consuming the caller's JSON.
- [x] Extend `CCBlockStateLoader` JSON compatibility.
  - [x] Compile vanilla item override predicates and named variant targets, register targets before stitching, and retain fallback model overrides. `PredicateVariantsTest` checks vanilla rule encoding, priority and inheritance.
  - [x] Pass unhandled root and variant fields to `IModel.process` as JSON strings. Defaults override root fields, variants override defaults, and explicit `custom` wins within a variant (`BlockStateModelDataTest`).
  - [x] Support `textures.particle_<face>` in defaults and variants. `SidedParticleTest` checks atlas dependencies, face overrides, fallback and destruction effects.
- [x] Pipe Forge `BakedQuad` and CCL `CCQuad` into active batches through `CCRenderState.pipe`. `QuadPipeTest` covers format conversion and baking metadata.
- [x] Provide fixed-light full-block and cuboid rendering. `UnlitBlockTest` checks output lightmap values, face masks and restoration of the caller's lighting pipeline.
- [x] `BakingVertexBuffer` accepts independent triangles and quads. `BakingVertexBufferTest` verifies packed attributes, per-primitive sprites, and rejection of incomplete batches.
- [x] The default `ICCBlockRenderer` damage callback reuses normal geometry and remaps its sprite-local UVs onto the crack stage.
  - [x] Existing overrides still receive the original damage sprite and provide their own crack UVs.
  - [x] Remap UVs in the packed quad during baking, skip empty batches, and restore the temporary buffer on failure.

### Rendering / Performance

- [x] Index atlas sprite UV ranges into spatial buckets for `VertexDataUtils.getSpriteForUV`.
  - [x] Invalidate at stitch start and publish a fresh atlas snapshot after stitching (`SpriteIndexTest`).
  - [x] Synchronize snapshot publication and never traverse the mutable uploaded-sprite map on a cached lookup.
- [x] Cache named shader sources in `ShaderHelper`; arbitrary input streams are not cached.
  - [x] Scope entries to resource manager and `ResourceLocation`.
  - [x] Clear on resource reload; `ShaderResourceTest` checks same-manager refresh and manager replacement.
- [ ] Expand `GlStateTracker` into a useful GL leak analyzer (`src/main/java/codechicken/lib/render/state/GlStateTracker.java:14-16`).  
  - [ ] Compare saved pre/post states automatically.  
  - [ ] Detect changes made through both raw OpenGL and `GlStateManager`.  
  - [ ] Cover the remaining relevant GL state categories.  
- [x] Report shader compile/link failures with the operation, GL object ID, shader descriptors and driver log in a Minecraft crash-report category.
- [x] `BlockDamageTest` verifies local positions, automatic/manual UVs and recovery after failure. Manual damage skips source-sprite lookup; dynamic geometry is not cached and vanilla still applies lighting.

### Model / Format Features

- [x] `OBJParser.parseMaterials` returns ordered geometry parts and their MTL materials without changing the old group-only API.
  - [x] Resolve `mtllib`, `newmtl`, `usemtl`, RGB `Kd`, `d`/`Tr` opacity and relative or namespaced `map_Kd` textures.
  - [x] Ignore unrelated MTL properties. Reject unknown used materials and unsupported diffuse texture options (`ObjMaterialsTest`).
- [ ] Add JSON support to `DummyBakedModel` if callers still need configurable fallback models (`src/main/java/codechicken/lib/model/DummyBakedModel.java:17`).  
- [x] Bake only the requested oriented face in `SimpleBlockRenderer`; general and culled buckets do not overlap. `SimpleBlockFacesTest` checks all 24 orientations.
- [ ] Complete the `CCModelBox` model conversion/API (`src/main/java/codechicken/lib/model/modelbase/CCModelBox.java:10`).  
- [ ] Consider adding more Platonic solids to `CCModelLibrary` (`src/main/java/codechicken/lib/render/CCModelLibrary.java:9`).  
- [x] `DistanceRayTraceResult.copy()` snapshots hit geometry and distance while preserving entity and hit-info references.

### API Safety / Refactoring

- [x] Validate the return type of `ReflectionManager.newInstance_Unsafe()`.
  - [x] Check assignability before initializing the implementation or invoking its constructor.
  - [x] Include mapped class, constructor descriptor and requested type in the error (`ConstructorMappingTest`).
- [ ] Review and simplify the defensive null checks in `FluidUtils` (`src/main/java/codechicken/lib/fluid/FluidUtils.java:16`).  
  - [ ] Confirm Forge capability and legacy fluid contracts before removing checks.  
- [x] Rework `TextureUtils` icon registration API.
  - [x] Add a top-level texture `IIconRegister`; keep the nested interface as a subtype for existing binaries.
  - [x] Declare the internal callback collection as `List` without exposing mutable storage to callers.
  - [x] Add `registerAtlasSprites` and retain `addIconRegister` as a bridge. Both receive stitch callbacks in `SpriteIndexTest`.
- [x] Add `LambdaUtils.forAll` with short-circuit semantics; retain the deprecated predicate overload of `forEach` as a binary-compatible bridge.
- [x] Retain `CCRSConsumer` as a per-quad adapter: offset, face and tint have a shorter lifetime than the thread-local render state.
- [ ] Add a copy operation to the model-base compatibility layer (`src/main/java/codechicken/lib/model/modelbase/CCModelBase.java:17`, `CCModelRenderer.java:18`).  
  - [ ] Decide whether the intended wrapper should pull data from existing vanilla `ModelBase` instances.  
  - [ ] Define the animation-callback API before implementing the wrapper.  

### Documentation

- [x] Document the root-to-leaf, dot-separated translation keys on `IConfigTag`.
- [x] Document the item-block sprite provider and single-use PNG/metadata wrapper contracts.
- [x] Document the vertex consumers' lifetimes and data layout, and the atlas sampling and interpolation in `DigIconParticle`.
- [x] Document cube orientation, face selection, per-metadata bakery dispatch, cache keys and the `ccl:cube` layered texture syntax.
- [ ] Document and reorder the utility methods in `RenderUtils` (`src/main/java/codechicken/lib/render/RenderUtils.java:22`).  

### Compatibility / Cleanup

- [ ] Decide whether the `1.13` compatibility TODOs are still relevant to the maintained `1.12.x` branch (`src/main/java/codechicken/lib/render/item/CCRenderItem.java:100`, `src/main/java/codechicken/lib/model/bakedmodels/ModelProperties.java:64`).  
  - [ ] Remove stale migration comments if the behavior is intentionally 1.12-only.  
  - [ ] Otherwise move the compatibility work to the appropriate version branch or issue.  
- [x] Renderers own sprite declarations; keep automatic callback subscription at render-type registration for compatibility.
- [ ] Review the tooltip clipping workaround in `GuiDraw` and implement correct top-bound clipping (`src/main/java/codechicken/lib/gui/GuiDraw.java:160`).  
- [x] Atlas callbacks register sprites only. Block, model and render-type registration remain explicit.

### Deferred / Archive

- [ ] Decide whether the archived QB importer is still needed (`archive/codechicken/lib/render/QBImporter.java:20`).  
  - [ ] Remove it from the archive if no supported code uses it.  
  - [ ] Otherwise document its supported format and maintenance status.  
