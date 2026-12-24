CodeChickenLib
==============
This is a library of systems to help make various aspects of minecraft modding easier.
It contains libraries for 3D math and transformations, model rendering, packets, config, colours, asm and a few other things.

Current maven: http://maven.arcseekers.com/releases/

This branch targets Minecraft 1.12.2 on Outlands and uses the Java 25.

CCL blockstates can declare vanilla item `overrides` at the root, in `defaults`, or in a variant.
An explicit list replaces the inherited list; `[]` clears it. Targets can name a model or a CCL
variant, e.g. `{"predicate":{"example:charge":0.75},"model":"example:tool","variant":"mode=full"}`.
Later matching entries win. In a variant's `textures`, `particle_up` through `particle_east` select
sprites for individual hit faces. Omitted faces retain the base model's particles.

Join us on IRC:
- Server: Esper.net
- Channel: ChickenBones
