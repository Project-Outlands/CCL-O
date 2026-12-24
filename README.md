CodeChickenLib
==============
This is a library of systems to help make various aspects of minecraft modding easier.
It contains libraries for 3D math and transformations, model rendering, packets, config, colours, asm and a few other things.

Current maven: http://chickenbones.net/maven/

This branch targets Minecraft 1.12.2 on Outlands and uses the Java kit from
Project-Outlands/MDK-Unimined (revision `e5d9fa1`). Outlands `0.14.1` provides JOML `1.10.9` on the
launcher classpath; CCL uses it for matrix and quaternion math without bundling a second copy. With JDK 25, run
`./gradlew build` (`.\gradlew.bat build` on Windows) to run the tests and produce
`build/libs/codechickenlib-3.3.8-universal.jar`. Use `runClient` or `runServer`
for a development launch.

CCL blockstates can declare vanilla item `overrides` at the root, in `defaults`, or in a variant.
An explicit list replaces the inherited list; `[]` clears it. Targets can name a model or a CCL
variant, e.g. `{"predicate":{"example:charge":0.75},"model":"example:tool","variant":"mode=full"}`.
Later matching entries win. In a variant's `textures`, `particle_up` through `particle_east` select
sprites for individual hit faces. Omitted faces retain the base model's particles.

Join us on IRC:
- Server: Esper.net
- Channel: ChickenBones
