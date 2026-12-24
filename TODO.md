# CodeChickenLib TODO

CodeChickenLib `1.12.x` / `3.3.8` TODO summary. The inventory covers 51 TODO markers in active source code and 1 deferred marker in `archive/`; TODOs emitted by external runtime logs are excluded.  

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
- [x] Report shader compile/link failures with the operation, GL object ID, shader descriptors and driver log in a Minecraft crash-report category.
- [x] `BlockDamageTest` verifies local positions, automatic/manual UVs and recovery after failure. Manual damage skips source-sprite lookup; dynamic geometry is not cached and vanilla still applies lighting.

### Model / Format Features

- [x] `OBJParser.parseMaterials` returns ordered geometry parts and their MTL materials without changing the old group-only API.
  - [x] Resolve `mtllib`, `newmtl`, `usemtl`, RGB `Kd`, `d`/`Tr` opacity and relative or namespaced `map_Kd` textures.
  - [x] Ignore unrelated MTL properties. Reject unknown used materials and unsupported diffuse texture options (`ObjMaterialsTest`).
- [x] No in-tree caller needs a configurable `DummyBakedModel`. Keep the public programmatic placeholder; packs can use vanilla empty `elements` and `display` without a dedicated loader.
- [x] Bake only the requested oriented face in `SimpleBlockRenderer`; general and culled buckets do not overlap. `SimpleBlockFacesTest` checks all 24 orientations.
- [x] Convert vanilla ModelBox faces and UVs into independent CCL quads and export pixel-space `CCModel` geometry.
- [x] Add an independent unit-radius octahedron mesh in triangle or quad mode. `PlatonicModelTest` verifies outward winding and all eight faces.
- [x] `DistanceRayTraceResult.copy()` snapshots hit geometry and distance while preserving entity and hit-info references.

### API Safety / Refactoring

- [x] Validate the return type of `ReflectionManager.newInstance_Unsafe()`.
  - [x] Check assignability before initializing the implementation or invoking its constructor.
  - [x] Include mapped class, constructor descriptor and requested type in the error (`ConstructorMappingTest`).
- [x] Query a fluid capability once; enum and integer face overloads now use the same fallback for absent tiles/handlers.
  - [x] Outlands `ICapabilityProvider.getCapability` is nullable and requires no preceding `hasCapability`. `FluidStack` rejects null/unregistered fluids; its NBT loader may still return null.
- [x] Rework `TextureUtils` icon registration API.
  - [x] Add a top-level texture `IIconRegister`; keep the nested interface as a subtype for existing binaries.
  - [x] Declare the internal callback collection as `List` without exposing mutable storage to callers.
  - [x] Add `registerAtlasSprites` and retain `addIconRegister` as a bridge. Both receive stitch callbacks in `SpriteIndexTest`.
- [x] Add `LambdaUtils.forAll` with short-circuit semantics; retain the deprecated predicate overload of `forEach` as a binary-compatible bridge.
- [x] Retain `CCRSConsumer` as a per-quad adapter: offset, face and tint have a shorter lifetime than the thread-local render state.
- [x] Deep-copy registered CCL parts, child links, boxes, UV offsets and poses; `CCModelRenderer.copyTo` also copies individual subtrees.
  - [x] `VanillaModelAdapter` snapshots actual vanilla geometry, including mirrored/expanded boxes, once.
  - [x] `animate(Consumer<T>)` runs the caller's animation on the original model then synchronizes poses. `VanillaModelAdapterTest` checks geometry, hierarchy, rotations and independent copies.

### Documentation

- [x] Document the root-to-leaf, dot-separated translation keys on `IConfigTag`.
- [x] Document the item-block sprite provider and single-use PNG/metadata wrapper contracts.
- [x] Document the vertex consumers' lifetimes and data layout, and the atlas sampling and interpolation in `DigIconParticle`.
- [x] Document cube orientation, face selection, per-metadata bakery dispatch, cache keys and the `ccl:cube` layered texture syntax.
- [x] Group `RenderUtils` by drawing purpose and document batch ownership, coordinate spaces, mutated bounds and borrowed UV transforms.

### Compatibility / Cleanup

- [x] Resolve the old 1.13 notes against the pinned 1.12.2 loader: use the public Forge mesher lookup and retain lazy particle fallback for pre-stitch model construction. No cross-version migration remains.
- [x] Renderers own sprite declarations; keep automatic callback subscription at render-type registration for compatibility.
- [x] Clamp tooltip placement after wrapping and title spacing. Oversized tooltips keep their title visible (`TooltipLayoutTest`).
- [x] Atlas callbacks register sprites only. Block, model and render-type registration remain explicit.

### Math Backend

- [x] Use the Outlands-provided JOML `1.10.9` for matrix and quaternion operations.
  - [x] Delegate `Matrix4` multiplication, transforms, transpose and inversion to `Matrix4d` while preserving CCL field, array and Forge conversion conventions.
  - [x] Delegate `Quat` multiplication, normalization and vector rotation to `Quaterniond`; add lossless double and float conversion methods.
  - [x] Add `Vector3`/`Vector3dc` conversions without replacing the Minecraft-aware vector API.
  - [x] Keep JOML off the universal jar; Outlands supplies it on the launcher classpath, with development and test dependencies declared explicitly.
  - [x] `Matrix4Test` and `QuatTest` compare operations against JOML and cover buffer layout, public-field synchronization, singular matrices and conversion aliasing.

### Deferred / Archive

- **Out of scope for 1.12.x:** Keep `GlStateTracker` as is. The proposed leak analyzer (automatic before/after comparison, detection of raw OpenGL and `GlStateManager` changes, and expanded state coverage) was waived, not implemented.
- [x] Only the unbuilt historical QBConverter referenced the QB importer. Removed the importer and documented where to recover the historical tool in `archive/README.md`.
