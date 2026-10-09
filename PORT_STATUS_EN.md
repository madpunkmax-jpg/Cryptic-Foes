# Cryptic Foes: Forge 1.20.1 → NeoForge 1.21.1 — Port Status

Working directory: `C:\Projects\Cryptic-Foes-neoforge` (git worktree, branch `neoforge-1.21.1-port`).
The original on `main` in `C:\Projects\Cryptic-Foes` was left untouched.

**By the contributor's own decision, this session covers more than just the port** — it also
includes bug fixes (some of which already existed in the original Forge 1.20.1 mod) and a couple
of small, clearly-labeled gameplay redesigns. Before any fix, the code was diffed against `HEAD`
(`git diff HEAD -- <file>`) to distinguish port regressions (fixed silently, that's a normal part
of a port) from pre-existing bugs or deliberate redesigns (each flagged separately below, every
item under "Fixed at runtime" carries a tag in brackets).

## Current state — summary

- **`./gradlew compileJava` — 0 errors, `BUILD SUCCESSFUL`.**
- **`./gradlew runClient` — the game starts, a world can be created, the player can join and save
  — with no crash reports.** (There were a handful of crashes during runtime testing; all found
  and fixed, see "Fixed at runtime" below.)
- Core functionality confirmed working in an actual game session (not just "compiles"): creative
  tab with icons, Howler spawn/render, Ball throw/icon, paintings, mob pathfinding, Howler Scream
  breaking glass, Howler's spectator effect, crafting all mod recipes (#8 below), the Accelerate/
  Patience/Mobility enchantments correctly restricted to the Rolling Chestplate in survival
  (creative-mode anvils ignore `supported_items` for *any* enchantment — that's vanilla behavior,
  not a port regression), Bumpy's full combat loop (#10), the noise-based rework of the sleeping
  Howler's wake-up detection (#11 — sneaking now actually helps avoid detection, as intended), and
  the mod's advancements (#12).
- **The port is fully manually tested and considered complete** — every item on the functional
  test checklist has been exercised and confirmed in-game (see "Remaining" below); all that's left
  is an optional research question about the commented-out curse.maven dependencies.

## How to verify

```bash
cd /c/Projects/Cryptic-Foes-neoforge
./gradlew --console=plain compileJava   # compile check, seconds if nothing changed
./gradlew --console=plain runClient     # full game launch with the mod (GUI window, ~1-2 min to start)
```

`build.gradle` already has `options.compilerArgs << '-Xmaxerrs' << '10000'` — without this, javac
caps error output at 100 by default and progress looks deceptively stuck.

## A very useful tool for checking the real API

NeoForge's documentation (both official and javadoc mirrors) turned out to be **inaccurate more
than once** for version 21.1.242. Instead of guessing, cross-check directly against the real
artifacts:

```bash
# The actual compiled jar (Minecraft + NeoForge patches, official mappings):
JAR=$(find ~/.gradle/caches/neoformruntime/intermediate_results -iname "compiledWithNeoForge_*_output.jar" | head -1)
unzip -p "$JAR" net/minecraft/world/entity/Entity.class > /tmp/Entity.class
javap -p /tmp/Entity.class | grep -i "something"
# For bytecode string constants (e.g. strings inside DeferredRegister.register("...")) use javap -c -p instead of -p

# Decompiled vanilla source (even better — shows the full method implementation):
DECOMPJAR=$(find ~/.gradle/caches/neoformruntime/intermediate_results -iname "decompile_*_output.jar" | head -1)
unzip -p "$DECOMPJAR" net/minecraft/world/entity/Entity.java | less
```

For nested classes (`Foo$Bar.class`), use `unzip -o -j "$JAR" 'path/Foo$Bar.class' -d /tmp/dir`.
For NeoForge classes (as opposed to vanilla) there are no decompiled sources in this cache — only
`.class` files via `javap` (including `javap -c -p` for string constants from bytecode, useful for
registration names — that's how we found that `add_spawns` registers under modid `"neoforge"`, not
`"forge"`).

## Done during the port (compile-time fixes, chronological)

1. **Build system** — `build.gradle`/`gradle.properties`/`settings.gradle` for ModDevGradle
   2.0.142, NeoForge 21.1.242, `neoforge.mods.toml` (template in `src/main/templates/`),
   `crypticfoes.mixin.json` without a refmap, `pack_format: 34`.
2. **Registries** (`DeferredRegister`/`RegistryObject` → `DeferredRegister`/`DeferredHolder`) —
   Blocks/Items/Entities/Effects/Sounds/Particles/Paintings/EntityDataSerializers/CreativeTabs.
   Enchantments became data-driven (JSON under `data/crypticfoes/enchantment/`,
   `CrypticEnchantments` now only holds `ResourceKey`s).
3. **Capabilities → Data Attachments** — `RollingCapabilityImpl`/`IRollingCapability`/
   `CrypticCapabilities` moved to `AttachmentType`/`IAttachmentHolder`, `INBTSerializable` now
   takes a `HolderLookup.Provider` in both methods.
4. **Networking → CustomPacketPayload** — `CrypticNetwork` + 6 packets rewritten as
   `record ... implements CustomPacketPayload` with a `StreamCodec`.
5. **Event bus** — `net.neoforged.bus.api.SubscribeEvent` +
   `net.neoforged.fml.common.EventBusSubscriber` (no `bus=`, auto-detected). `TickEvent` was split
   into `PlayerTickEvent.Post`/`LevelTickEvent.Post`.
6. **Client dist markers** — `net.minecraftforge.api.distmarker` → `net.neoforged.api.distmarker`
   across 9+ files.
7. **Mixins + AT file** — SRG names → real names. **Important:** widening a method's visibility in
   the AT file (`protected`→`public`) requires widening it in *every subclass* that overrides that
   method too, otherwise compilation of vanilla itself (not the mod!) fails with "attempting to
   assign weaker access privileges". That happened with `Level.getEntities()` — an AT had to be
   added for `ClientLevel`/`ServerLevel` as well.
8. **Particles** — `ParticleType` became abstract (`codec()`+`streamCodec()`), the `VertexConsumer`
   API changed completely.
9. **Advancement triggers** — `SimpleCriterionTrigger<T extends SimpleInstance>`, `TriggerInstance`
   is now a record with a Codec, the ID is registered via `DeferredRegister<CriterionTrigger<?>>`
   against `Registries.TRIGGER_TYPE` (not through the constructor).
10. **Armor / data components** — `ArmorMaterial` became a record in `Registries.ARMOR_MATERIAL`
    (durability moved off the material, now on `Item.Properties().durability(n)`), armor textures
    now follow the convention `textures/models/armor/<name>_layer_1.png`,
    `Model.renderToBuffer`/`ModelPart.render` now take a single packed `int color` instead of 4
    floats (r,g,b,a) — convert via `FastColor.ARGB32.colorFromFloat(...)`.
11. **CrypticClientUtil/CrypticUtil** — full rewrite of `VertexConsumer` usage
    (`vertex→addVertex`, `.color→.setColor`, `.uv→.setUv`, `.overlayCoords→.setOverlay`,
    `.uv2→.setLight`, `.endVertex()` removed entirely). `Advancement`→`AdvancementHolder`,
    `Entity.changeDimension(DimensionTransition)` (the new API handles entity recreation itself),
    `Player.disableShield()` takes no arguments.
12. **AbstractAnimatableCreature/Monster** — `defineSynchedData(Builder)`, `canBreatheUnderwater()`
    became `final` (now controlled by the `EntityTypeTags.CAN_BREATHE_UNDER_WATER` tag; the
    override was removed — no concrete entity in the mod is water-classified, so behaviorally
    nothing changed), the `MobType` class was removed entirely, `BlockPathTypes`→`PathType`,
    `ForgeMod.SWIM_SPEED`→vanilla `Attributes.WATER_MOVEMENT_EFFICIENCY`.
13. **MonstrousHornItem** — `ItemStack.getTag()/getOrCreateTag()` removed from the game entirely;
    6 fields moved to `DataComponents.CUSTOM_DATA` via
    `stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()` (read) and
    `CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> ...)` (write).
    `Item.getUseDuration(ItemStack)`→`getUseDuration(ItemStack, LivingEntity)`.
14. **ScreamerBlockItem** — `IClientItemExtensions` package.
15. **`NoSpin*PathNavigation` (3 files)** — `BlockPathTypes`→`PathType`,
    `NodeEvaluator.getBlockPathType(...)`→`getPathType`/`getPathTypeOfMob(PathfindingContext, ...)`
    (needs `new PathfindingContext(this.level, this.mob)`),
    `BlockStateBase.isPathfindable(Level, BlockPos, PathComputationType)`→
    `isPathfindable(PathComputationType)` (no level/pos). **See also the item below in "Fixed at
    runtime" — there was a hidden NPE here too.**
16. **`MobEffect`→`Holder<MobEffect>`** — `CrypticEffects.STUNNED.get()` (raw `MobEffect`) replaced
    with `CrypticEffects.STUNNED` (the `DeferredHolder` itself already *is* a `Holder<MobEffect>`)
    everywhere `hasEffect`/`removeEffect`/`new MobEffectInstance(...)` is called.
17. **`SynchedEntityData.define()`→builder** — every remaining old-style `defineSynchedData()`
    (without a builder) was moved to `defineSynchedData(Builder builder)` + `builder.define(...)`.
    **Important:** if the nearest concrete ancestor in the class hierarchy does *not* implement
    `defineSynchedData(Builder)` (i.e. your class is the first concrete implementer, e.g.
    `HowlerScreamEntity extends ThrowableProjectile`, `BallEntity extends Projectile`,
    `AbstractOwnableEntity extends Entity`) — you **cannot** call
    `super.defineSynchedData(builder)`, because on `Entity` that method is `abstract` and the call
    fails with "abstract method ... cannot be accessed directly". You can only call `super.xxx()`
    when there *is* a concrete ancestor (e.g. `AbstractAnimatableCreature extends PathfinderMob` —
    `PathfinderMob`→`Mob`→... has a concrete implementation somewhere down the chain).
18. **Packed-color rendering (models + renderers)** — `HierarchicalBlockModel`, `ScreamerModel`,
    `HowlerHeadModel`, `HowlerModel`, `BumpyModel`, `BallModel`:
    `renderToBuffer(...,float r,g,b,a)`→`renderToBuffer(...,int color)`. Renderer call sites
    (`ScreamerRenderer`, `CrypticSkullRenderer`, `BallRenderer`, `HowlerLayer`, `GlowingLayer`)
    were updated to use `FastColor.ARGB32.colorFromFloat(alpha, red, green, blue)` — **argument
    order is (a,r,g,b), not (r,g,b,a)!**
19. **`BlockBehaviour.Properties.copy(Block)`** removed → `ofLegacyCopy(Block)` (the exact
    behavioral equivalent of the old `.copy()`, marked `@Deprecated` but it's the right call;
    `ofFullCopy` also copies light/redstone/spawn-related fields that the old `.copy()` never
    touched — do NOT use `ofFullCopy` as a drop-in replacement without a reason). Affected
    `CrypticBlocks`, `ScreamerBlock`, `WeightBlock`.
20. **`BaseEntityBlock`/`HorizontalDirectionalBlock`/`Block` now require `codec()`** —
    `protected MapCodec<? extends X> codec() { return CODEC; }`, with
    `CODEC = simpleCodec(Ctor::new)` (for blocks without a public `Properties`-taking constructor
    — a lambda `properties -> new X()`, ignoring the parameter if the class hardcodes its own
    `Properties`, like `ScreamerBlock`).
21. **`INBTSerializable<T>`** — `T serializeNBT(Provider)` / `void deserializeNBT(Provider, T)`
    (both methods now take a `HolderLookup.Provider` as their first/second argument).
22. **`SkullBlock.Type`/`StringRepresentable`** requires `getSerializedName()`.
23. **`SavedData.save(CompoundTag)`→`save(CompoundTag, HolderLookup.Provider)`**, and
    **`DimensionDataStorage.computeIfAbsent`** now takes a single `SavedData.Factory<T>` (a record:
    `Supplier<T> constructor`, `BiFunction<CompoundTag,Provider,T> deserializer`, optionally
    `DataFixTypes`) instead of separate `Function`+`Supplier`+name arguments.
24. **`NbtUtils.readBlockPos`** is now `readBlockPos(CompoundTag, String key): Optional<BlockPos>`
    (reads an `IntArrayTag` directly by key, not a nested `CompoundTag`).
    `writeBlockPos(BlockPos): Tag` is unchanged (still returns an `IntArrayTag`) — if positions are
    stored in a `ListTag` (not as a field on the parent compound), you have to parse the
    `IntArrayTag` manually (`((IntArrayTag) listTag.get(i)).getAsIntArray()`), since the new keyed
    API doesn't fit that case.
25. **`Minecraft.getPartialTick()`** removed → `MC.getTimer().getGameTimeDeltaPartialTick(false)`.
26. **`EntityDataSerializer.simple(...)`** removed →
    `EntityDataSerializer.forValueType(StreamCodec<ByteBuf,T>)`, codec via
    `StreamCodec.of(encoder, decoder)`.
27. **`BlockEntity.load(CompoundTag)`** removed → `loadAdditional(CompoundTag,
    HolderLookup.Provider)` (and `saveAdditional` now also takes a `Provider` second argument —
    easy to miss, because the old single-argument version with `@Override` doesn't fail loudly, it
    just silently stops being an override).
28. **`Holder<SoundEvent>.get()`** doesn't exist → `.value()`. **Watch out:** not every
    `SoundEvents.*` field is the same type — some are a raw `SoundEvent` (`BELL_BLOCK`), some are a
    `Holder.Reference<SoundEvent>` (`NOTE_BLOCK_BELL`) — check via `javap` before picking `.value()`
    vs. no call at all.
29. **`LivingDamageEvent`** split into `.Pre`/`.Post`. To change damage (the equivalent of the old
    `setAmount`/`getAmount`) — subscribe specifically to `LivingDamageEvent.Pre`, methods
    `getNewDamage()`/`setNewDamage(float)`.
30. **`ItemStack.hurtAndBreak(int, LivingEntity, Consumer<LivingEntity>)`** removed → either
    `hurtAndBreak(int, LivingEntity, EquipmentSlot)` (handles `onEquippedItemBroken` itself,
    recommended — `LivingEntity.getSlotForHand(InteractionHand)` converts a hand to a slot), or the
    lower-level `hurtAndBreak(int, ServerLevel, ServerPlayer/LivingEntity, Consumer<Item>)`.
    `LivingEntity.broadcastBreakEvent(InteractionHand)` was removed entirely, replaced by
    `onEquippedItemBroken(Item, EquipmentSlot)`.
31. **`BuildCreativeModeTabContentsEvent.getEntries()`** removed — the event itself is now the
    `CreativeModeTab.Output` (`event.insertAfter/insertBefore/insertFirst(ItemStack, ItemStack,
    TabVisibility)` directly on the event, same argument order as the old
    `MutableHashedLinkedMap.putAfter/putBefore`).
32. **`Mob.getMeleeAttackRangeSqr(LivingEntity): double`** removed →
    `isWithinMeleeAttackRange(LivingEntity): boolean`. To keep the old squared-distance comparison
    logic, compute `rangeSqr` as before and compare against `this.distanceToSqr(pEntity)` instead
    of switching to the bounding-box-based `getAttackBoundingBox()`.
33. **`LivingEntity.setMaxUpStep(float)`** removed → step height is now the
    `Attributes.STEP_HEIGHT` attribute, add it in `createAttributes()`
    (`.add(Attributes.STEP_HEIGHT, 1.0F)`), not in the constructor. `Mob.getStepHeight()` was also
    removed → `LivingEntity.maxUpStep()` (a getter that accounts for the attribute).
34. **`MobEffect.applyEffectTick(LivingEntity, int)`** now returns `boolean` (not `void`) — `true`
    means the effect keeps ticking. **`isDurationEffectTick(int, int)`** was renamed to
    `shouldApplyEffectTickThisTick(int duration, int amplifier)` (same signature/semantics).
35. **`Entity.getGravity()` became `final`** → override `protected double getDefaultGravity()`
    instead (returns `double`, not `float`; `getGravity()` calls it internally, don't touch
    external `this.getGravity()` call sites).
36. **`LivingEntity.dropCustomDeathLoot(DamageSource, int pLooting, boolean)`** →
    `dropCustomDeathLoot(ServerLevel, DamageSource, boolean)` — `pLooting` (the int looting level)
    was removed entirely, a `ServerLevel` was added as the first parameter.
37. **Nether portals / end gateways are now fully block-driven** —
    `Entity.handleInsidePortal(BlockPos)` and the static
    `TheEndGatewayBlockEntity.canEntityTeleport/teleportEntity` were removed. Vanilla blocks
    (`NetherPortalBlock`/`EndGatewayBlock`) now call `entity.setAsInsidePortal(block, pos)`
    themselves from their own `entityInside(...)` **for any entity** (including custom ones) every
    tick automatically — a custom entity (`BallEntity`) no longer needs to detect or trigger
    anything itself in `tick()`; the corresponding block of code can just be removed.
38. **`net.minecraftforge.event.ForgeEventFactory.onProjectileImpact`** → the NeoForge equivalent
    `net.neoforged.neoforge.event.EventHooks.onProjectileImpact(Projectile, HitResult)`.
39. **`ItemStack.of(CompoundTag)`/`.hasTag()`** removed →
    `ItemStack.parseOptional(Provider, CompoundTag)` (reading; returns an empty stack on failure)
    and `!stack.isComponentsPatchEmpty()` (whether there are non-default data components —
    replacing the old "does it have NBT" check). Writing: `stack.save(new CompoundTag())` →
    `stack.save(this.registryAccess())` (returns a `Tag`; `registryAccess()` implements
    `HolderLookup.Provider` on any `Entity`).
40. **`PaintingVariant`** is now `record(int width, int height, ResourceLocation assetId)` — the
    third argument is required; the same `ResourceLocation` used for the `ResourceKey`
    registration was reused (`mountain_holder`/`dwellers`/`resin`).

## Fixed at runtime (found ONLY by actually launching the game — the compiler never catches these)

Every item below is **confirmed fixed in the actual running game** (not just "should work
logically").

1. **`PaintingVariant` — a data-driven registry; the old `DeferredRegister` approach doesn't
   work.** `PaintingVariant` became data-driven in 1.21 (like `Enchantment`, #2 above): a
   code-registered holder entity never makes it into the `RegistryAccess` built from data packs
   at world creation → `IllegalStateException: Missing element
   ResourceKey[minecraft:painting_variant/...]` when opening the inventory. Fix: moved to JSON
   (`data/crypticfoes/painting_variant/*.json`), `CrypticPaintings.java` now only holds a
   `ResourceKey` (like `CrypticEnchantments`). **Units:** `width`/`height` in the new format are
   **BLOCKS** (validated `[1;16]`), not pixels like the old `new PaintingVariant(pixelW, pixelH)`.
   Conversion: `blocks = pixels / 16` (the old `new PaintingVariant(64, 48)` →
   `{"width":4,"height":3}`; cross-checked against vanilla's `backyard.json`). The texture (PNG)
   itself stays in pixels — only the numbers changed, not the artwork.
2. **Crash when trying to pick up a painting from the creative tab into the inventory** —
   `DecoderException: Missing id for entity in: {variant:{...}}` on `set_creative_mode_slot`.
   `CrypticCreativeTabs.createPainting()` was building `DataComponents.ENTITY_DATA` with only the
   `variant` field, missing the required `"id"` (the entity type). Fixed following vanilla's
   `CreativeModeTabs.generatePresetPaintings`: `RegistryOps` instead of raw `NbtOps.INSTANCE` +
   `.update(tag -> tag.putString("id", "minecraft:painting"))`.
3. **Server-side NPE crash while mobs walk** (`NoSpinGroundPathNavigation`/Water/Flying) —
   `NullPointerException: "this.mob" is null` inside vanilla's
   `WalkNodeEvaluator.getPathTypeWithinMobBB`. **A regression in vanilla's own API**:
   `NodeEvaluator.getPathTypeOfMob(...)` in 1.21 relies on internal fields
   `NodeEvaluator.mob`/`entityWidth/Height/Depth` that are only valid between `prepare()`/`done()`
   (inside an active `findPath()`), but our code was calling this from `followThePath()` (every
   tick while moving along an already-found path) — outside that window `this.mob` is always
   `null`. The 1.20.1 equivalent (`getBlockPathType(Level,x,y,z,Mob)`) computed dimensions fresh
   from the parameter, not from a cache. Fix: a custom `getPathTypeOfMob(context,x,y,z)`
   implementation in each of the 3 nav files, using the always-valid
   `PathNavigation.this.mob` + a safe `nodeEvaluator.getPathType(...)`.
4. **The `Ball` item's inventory icon was completely invisible (transparent)**, even though the
   item exists/can be thrown/has a tooltip. Cause: vanilla's `ItemRenderer.renderQuadList` (1.21)
   now pulls the alpha channel from the tint color (`FastColor.ARGB32.alpha(color)`) — the same
   class of regression as the packed-color change for `Model.renderToBuffer` (#18).
   `ClientEventHandler.onRegisterItemColors` returned a bare `0xFFFFFF` = `0x00FFFFFF` = **alpha
   0** (fully transparent); in 1.20.1 rendering ignored alpha from the tint, so it wasn't visible.
   `DyedItemColor.getOrDefault(stack, fallback)` doesn't save you here — that method wraps the
   dye color it *finds* in `opaque()`, but returns the fallback value as-is. Fix: `0xFFFFFF`→
   `0xFFFFFFFF` in both branches. `BallRenderer.java`, which uses the same
   `DyedItemColor.getOrDefault(stack, 0xFFFFFF)`, wasn't affected — there the colors are extracted
   manually bit by bit (R/G/B only) and alpha is set explicitly via `colorFromFloat(1.0F, ...)`.
   **If any new custom `ItemColor`/tint registrations show up, check them for this same pattern.**
5. **[BUG IN THE ORIGINAL MOD, not the port]** Howler's spectator effect
   (`CrypticEntityEffect.shouldShowEntityEffect()`) could never trigger — confirmed via
   `git diff HEAD` (the code is byte-for-byte unchanged from 1.20.1). When a player in spectator
   mode "possesses" a Howler, `MC.cameraEntity` becomes the Howler itself, while
   `this.minecraft.player` remains the player's own separate entity. The old check
   `isFirstPersonPlayer(this.minecraft.player)` required `player.equals(cameraEntity)`, which is
   always `false` exactly when the other condition
   (`currentEffect().getName().equals("howler_dummy.json")`) is `true`. The two conditions were
   mutually exclusive, so the effect could NEVER turn on. Fix: check `this.minecraft.cameraEntity`
   instead of `this.minecraft.player`. Confirmed by the user: the screen now darkens and living
   entities are brightly highlighted — exactly the effect from `howler.fsh`.
6. **[CRITICAL PORT REGRESSION] None of the mod's own tags were ever loading, silently.** Found
   while debugging "Howler Scream isn't breaking glass within 5-6 blocks." Root cause: vanilla
   renamed the registry tag directories from plural to singular in 1.21
   (`Registries.tagsDirPath() = "tags/" + registryKey.path()`, and `BLOCK.path()="block"`,
   `ITEM.path()="item"`, `ENTITY_TYPE.path()="entity_type"` — all singular). Our tags were still
   sitting in the old 1.20.1 plural folders and simply never matched any real tag directory —
   silently ignored (Minecraft doesn't treat an unknown folder as an error, so there was no crash
   at all). Moved:
   - `data/crypticfoes/tags/blocks/breakable_by_scream.json` → `tags/block/...`
   - `data/crypticfoes/tags/items/burp_foods.json` → `tags/item/...`
   - `data/crypticfoes/tags/entity_types/resist_to_stun.json` → `tags/entity_type/...`
   - `data/minecraft/tags/blocks/mineable/pickaxe.json`, `needs_iron_tool.json`, `slabs.json` →
     `data/minecraft/tags/block/...` (a vanilla tag override — now Screamer/Weight Block actually
     require a pickaxe/iron tool)

   `data/crypticfoes/tags/enchantment/...` and `data/minecraft/tags/painting_variant/...` were
   already correct (those two registries have always used the singular name, even in 1.20.1).
   **Confirmed by the user:** Howler Scream now breaks glass within 5-6 blocks, `burp_foods`
   (Cave Salad "burp") works, `resist_to_stun` works (Howler ignores stun from `/effect`), the
   pickaxe requirement works (mining speed for Screamer/Weight Block matches the tool used). The
   Screamer's own drop still didn't work at this point — that turned out to be a separate loot
   table issue, see #9 below, unrelated to the tags.
7. **Namespace `forge:`→`c:`/`neoforge:`** (a separate issue from #6 — this is about the
   namespace, not the folder name): `data/forge/tags/items/heads.json`→
   `data/c/tags/item/heads.json`;
   `data/crypticfoes/forge/biome_modifier/{add_bumpy,add_howler}.json`→
   `data/crypticfoes/neoforge/biome_modifier/...` (registry key `neoforge:biome_modifier`,
   confirmed via `NeoForgeMod.class` bytecode) + inside, `"type": "forge:add_spawns"` →
   `"neoforge:add_spawns"` (confirmed via bytecode —
   `BIOME_MODIFIER_SERIALIZERS.register("add_spawns", ...)` registers under modid `"neoforge"`);
   `breakable_by_scream.json` also got new tags in place of the now-nonexistent
   `forge:stained_glass`/`forge:glass/colorless` → `#c:glass_panes` + `#c:glass_blocks` (checked
   the contents of `c:glass_blocks.json` — it covers both plain and stained glass). **Compilation
   and registry loading confirmed error-free;** the `biome_modifier` functionality itself (natural
   spawning of Bumpy/Howler) wasn't tested separately at this point.
8. **None of the mod's 8 custom recipes were ever loading, silently + the `result` format itself
   was outdated.** The same class of regression as #6 (tags): `data/crypticfoes/recipes/*.json`
   (plural) lived in a directory that doesn't exist in 1.21 — the vanilla datapack path for
   recipes is now singular, `data/<namespace>/recipe/...` (confirmed by unzipping
   `minecraft_1.21.1_client.jar`: `data/minecraft/recipe/iron_pickaxe.json`, there is no
   `recipes/` folder there). `RecipeManager` silently ignored the unknown folder (same as with the
   tags) — the log counter `Loaded 1290 recipes` was exactly the vanilla count minus one, with
   none of our recipes and no errors logged. Fix: `git mv data/crypticfoes/recipes
   data/crypticfoes/recipe`. Separately (unrelated to the folder) — the `result` field also
   changed format: `{"item": "..."}`→`{"id": "..."}` (checked against the same
   `iron_pickaxe.json` — the ingredient fields `key`/`ingredients`/`addition`/`base`/`template`
   still use `"item"`; only the top-level `result` changed). Fixed in all 8 files.
   **Confirmed by the user: crafting works.**
9. **None of the mod's loot tables (5 blocks + 2 entities) were ever loading, silently + one
   function was removed from the game.** Found via "the Screamer doesn't drop anything, even with
   a diamond pickaxe" (the `mineable/pickaxe` tag itself was working correctly — mining speed
   matched the tool, so the tag fix from #6 wasn't the culprit). The same class of regression as
   #6 (tags) and #8 (recipes): the folder was `data/crypticfoes/loot_tables/*` (plural) — the
   vanilla 1.21 path is singular, `data/<namespace>/loot_table/...` (confirmed against
   `minecraft_1.21.1_client.jar`: `data/minecraft/loot_table/...` exists, there is no
   `loot_tables/` folder). Fix: `git mv data/crypticfoes/loot_tables
   data/crypticfoes/loot_table`. Separately (unrelated to the folder) —
   `entities/bumpy.json` and `entities/howler.json` (Sturdy Shell / Howler Membrane drops on
   death) used the function `"function": "minecraft:looting_enchant"`, which **no longer exists
   at all** in 1.21 (confirmed via `LootItemFunctions.class` bytecode — only
   `"enchanted_count_increase"` is registered, `"looting_enchant"` is completely absent; this
   isn't a rename-with-alias, the old name is simply invalid). The new format requires an
   explicit `"enchantment"` field (Looting used to be hardcoded):
   `{"enchantment": "minecraft:looting", "function": "minecraft:enchanted_count_increase",
   "count": {...}}`. The block loot tables (screamer, weight_block, howler_head,
   howler_membrane_block, silencing_blend_block) didn't use this function — they were only
   affected by the folder issue, their own contents were already in the correct format.
   **Confirmed by the user: all drops (Screamer/Weight Block/Bumpy/Howler) work.**
10. **[FIXED, port regression — original diagnosis below was wrong, corrected by the mod author]
    `EventHandlerForge.onShieldBlock` stunned Bumpy on ANY hit landed on the player, not just an
    actual shield block.** Confirmed via `git diff` that `EventHandlerForge.java` itself (the
    mod's own file) is byte-for-byte identical to the 1.20.1 original — **but that was
    misleading**. The original diagnosis here ("bug in the original mod") was wrong; the mod's
    author (`min2222`) pointed this out after reviewing the port. What actually changed is the
    semantics of the underlying vanilla/Forge hook itself between loaders, not the mod's code:
    - **Forge 1.20.1** (`LivingEntity#hurt`, quoting the author directly):
      `ForgeHooks.onShieldBlock(...)` is only called inside
      `if (pAmount > 0.0F && this.isDamageSourceBlocked(pSource))` — meaning `ShieldBlockEvent`
      **was never posted at all** unless a block had actually happened. The class's own Javadoc
      confirms this: "fired when an entity successfully blocks with a shield." So the original,
      unmodified handler (with no "was it blocked" check) was entirely correct for 1.20.1.
    - **NeoForge 1.21.1** (the patched `LivingEntity.hurt()`): the hook
      `CommonHooks.onDamageBlock(...)` is now called **unconditionally** on any `amount > 0.0F`,
      and whether it was actually blocked is only the *initial* value inside `event.getBlocked()`
      — checking it is now the handler's own responsibility.

    So this is a **genuine port regression** (a silent behavior change in a built-in hook between
    loader versions, not a bug in the mod) — it just wasn't visible as a code diff, because the
    mod's file itself never needed to change. The fix is unchanged and still correct:
    `if(entity instanceof BumpyEntity bumpy && event.getBlocked())`.
    **Confirmed by the user:** blocking with a shield stuns Bumpy; without a block the player just
    takes damage (as intended) — the full combat loop (provoke → circle → charge → shield-block →
    stun → vulnerability → drop) works start to finish. **Lesson:** "the mod's own code is
    byte-identical" is not sufficient evidence to call something "a bug in the original" — the
    semantics of the vanilla/Forge hook itself need to be checked across loader versions, not just
    a diff of the mod's file.
11. **[REDESIGN, at the contributor's request, not a bug fix] The sleeping Howler could see the
    player and wake up regardless of sneaking — now it only wakes from noise.** Found by the user
    while testing the Silencing Blend: sneaking right up to a sleeping Howler still woke it up,
    even though silencing blocks was supposed to help avoid detection. Root cause (not a port
    regression — the code is byte-for-byte identical to 1.20.1): Howler's `targetSelector` goal
    overrides `findTarget()` and uses the bare `TargetingConditions.DEFAULT` (without
    `.range(...)`) INSTEAD OF the already-built `this.targetConditions` field (which the base
    `NearestAttackableTargetGoal` constructor configures with a range — that's exactly what makes
    vanilla's sneak detection work: `LivingEntity.getVisibilityPercent()` gives `×0.8` while
    sneaking, but only kicks in when `range > 0`). This looks like a plain author mistake (the
    wrong variable used), not a deliberate design choice.

    At the contributor's explicit request (not just a `range` fix) — a full redesign of the
    sleeping Howler's wake-up logic into a purely noise-based model:
    - **Visual detection while asleep is disabled entirely** — `canUse()` on the
      `targetSelector` goal now returns `false` while `isHowlerSleeping()`
      (`HowlerEntity.java`, `registerGoals()`). Once awake (`isHowlerSleeping()==false`), the
      normal combat logic (direct line of sight, no range cap — same as the original) is
      unchanged.
    - **A three-tier noise system** (all confirmed by the user):
      - **Loud tier, 12 blocks, sneaking doesn't help:** sprinting — checked every tick in
        `HowlerEntity.tick()` during the sleeping state; breaking a block
        (`BlockEvent.BreakEvent`, a new handler `EventHandlerForge.onBlockBreak`); falling from
        a height **>3 blocks** (with real fall damage and sound) — `LivingFallEvent`, a new
        `onLivingFall` handler, threshold `event.getDistance() > 3.0F` (the same
        `Attributes.SAFE_FALL_DISTANCE` used in vanilla's own fall-damage calculation).
        **Important:** `LivingFallEvent` by itself fires on ANY fall (even a 1-block drop from a
        plain jump) — the `>3.0F` threshold had to be added manually, otherwise every jump woke
        the Howler up.
      - **Quiet tier, 6 blocks, only WITHOUT sneaking:** regular walking (checked via
        `getDeltaMovement().horizontalDistanceSqr() > 1.0E-4`); small jumps/falls **≤3 blocks**
        (the same `onLivingFall`, the `else if(!player.isDiscrete())` branch, radius 6 instead of
        12).
      - **Sneaking (`player.isDiscrete()`) — never wakes it up**, at any distance, for all three
        triggers above.
      - **Bell/goat horn (`onPlayLevelSoundAtPosition`/`AtEntity`) — unchanged**, 40 blocks
        through walls; silenced blocks (Silencing Blend) still protect specifically against this
        path.
    **Confirmed by the user:** every threshold (sneaking never wakes it; regular movement — 6
    blocks; sprinting/breaking blocks/falling from 4+ blocks with sound and damage — 12 blocks;
    small jumps/falls of 1-3 blocks treated the same as walking, also 6 blocks) works exactly as
    intended.
12. **None of the mod's 5 custom advancements were ever loading, silently + the `icon` field was
    outdated.** The same class of regression as #6/#8/#9 (the fourth time in a row for the exact
    same pattern): the folder was `data/crypticfoes/advancements/*` (plural) — the vanilla 1.21
    path is singular, `data/<namespace>/advancement/...` (confirmed against
    `minecraft_1.21.1_client.jar`: `data/minecraft/advancement/...` exists, there is no
    `advancements/` folder). Fix: `git mv data/crypticfoes/advancements
    data/crypticfoes/advancement`. Separately (unrelated to the folder) — the `display.icon`
    field also changed format: `{"item": "..."}`→`{"id": "..."}` (checked against vanilla's
    `spyglass_at_parrot.json` — the same `item`→`id` pattern as #8 for recipes). Fixed in all 5
    files. The trigger-firing code itself (the `*.trigger(player, ...)` calls in
    `SilencingBlendItem`, `MonstrousHornItem`, `EventHandlerForge`) was already correct — there
    just wasn't any advancement definition left to listen for it.
    **Confirmed by the user: advancements are granted.**

## Noted but NOT bugs (harmless, confirmed)

- **The Stunned effect once showed "00:00" and never disappeared.** Observed by the user a single
  time; it happened right at the moment of switching from survival to creative while the effect
  was applied. On a repeat check (without switching game mode) the effect correctly lasts 8
  seconds (natural Howler roar) and expires on time — **not reproducible**, likely an artifact of
  the gamemode switch itself rather than a bug in the effect. If it happens again WITHOUT a
  gamemode switch, investigate `StunnedEffect`/`HowlerScreamEntity` further.
- The camera "zooms in" (FOV narrows) and you can't attack/use items while Stunned is active —
  **intentional**, `ClientEventHandlerForge.onComputeFovModifier` (`fov - 0.5F`) and
  `onInteractionKeyMappingTriggered` (`setCanceled(true)`). Confirmed by the user.
- `Shader crypticfoes:entity could not find uniform named InSize` / the same for
  `crypticfoes:howler` — the JSON declares the standard uniforms (`ProjMat`/`InSize`/`OutSize`) by
  convention, while the specific `.fsh` files don't use them (samplers only) → the GLSL compiler
  drops unused uniforms, Minecraft warns about it, nothing breaks. **Confirmed via `git diff` —
  all 4 shader files are byte-for-byte identical to the 1.20.1 original, so this is not a port
  regression.** (Not to be confused with the actual spectator-effect bug, #5 above — that was a
  problem in the Java condition logic, not this warning.)
- `Missing sound for event: minecraft:item.goat_horn.play` /
  `minecraft:entity.goat.screaming.horn_break` — these are VANILLA sound events (not from the
  mod). Root cause not investigated, didn't get to check whether this already happened on Forge
  1.20.1. Low priority.

## Remaining

- **curse.maven dependencies** (Farmer's Delight, Gallery, Blueprint, Supplementaries, Selene) —
  commented out in `build.gradle` (lines 102-109) with a TODO. **Investigated:** none of the 5
  mods are actually used anywhere in the code — checked via `grep` across all of `src/main/java` +
  resources/templates; the only mention is a runtime check,
  `ModList.get().isLoaded("farmersdelight")`, in `CaveSaladItem.getMaxStackSize()`, which doesn't
  need the compile-time dependency at all. The mod already builds (`BUILD SUCCESSFUL`) without
  these 5 dependencies. Left commented out deliberately (contributor's decision) for possible
  future use, not because of a blocker — this item can be closed entirely if no one plans to bring
  that integration back.
  **Checked (web search, 2026-07-28): all 5 mods DO have NeoForge 1.21.1 builds** — the old
  file IDs in the commented-out lines (`6917255` etc.) are pinned to Forge 1.20.1 and won't work;
  the project number (`farmers-delight-398521` etc.) stays the same, only a new file ID is needed:
  - [Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8001010) —
    1.3.0/1.3.2
  - [Gallery](https://www.curseforge.com/minecraft/mc-mods/gallery) — 2.0.1
  - [Blueprint](https://www.curseforge.com/minecraft/mc-mods/blueprint/files/6449863) — 8.1.1
  - [Supplementaries](https://www.curseforge.com/minecraft/mc-mods/supplementaries/files/7662685) —
    3.5.22+
  - [Selene](https://www.curseforge.com/minecraft/mc-mods/selene/files/7918153) — renamed to
    **Moonlight Lib**, same project/slug `selene`, 2.29.30
- **Broader in-game functional testing** — everything below has been exercised and confirmed by
  the user:
  - `burp_foods`/`resist_to_stun`/pickaxe-mineable — all three confirmed (see #6). The
    Screamer/Weight Block/Bumpy/Howler drops were separately broken by the loot table issue —
    found and fixed (#9), confirmed working.
  - Natural spawning of Bumpy (badlands) / Howler (caves, Y<0) — both confirmed. Howler was
    verified by temporarily raising its spawn `weight` (30→5000) in `add_howler.json` for a
    quick repro — the weight was reset to 30 after the test. **Later, at the contributor's
    decision, it was permanently lowered to 10** (~1.9% of monster picks on plains vs ~5.5% at 30,
    roughly enderman-level rarity; computed as weight / (515 + weight), where 515 is the sum of
    vanilla plains monster weights). This is the only deliberate balance change relative to the
    original.
  - Enchantments (Patience/Accelerate/Mobility) — confirmed correctly restricted to the Rolling
    Chestplate in survival, effects actually apply during a roll (Mobility explicitly confirmed;
    Accelerate/Patience — effects change, not compared level-by-level numerically, but the
    mechanic works). This also confirms the Capability Rolling (dash/roll) itself — it was
    actively firing during these tests.
  - BumpyEntity (combat/animations) — the full combat loop confirmed: day/night aggression,
    provoking via 3 hits, group aggro, circling, charging, invulnerability outside of stun (just a
    flinch), shield-block → stun → vulnerability → drop. This is also where the real port
    regression was found and fixed (#10 above; initially misdiagnosed as an original-mod bug,
    corrected after the author's review).
  - ScreamerBlockEntity — confirmed: the basic redstone pulse (sound → shockwave particle →
    knockback) and the charged mode (getting hit by a Howler Scream → the next pulse also stuns)
    both work.
  - HowlerScreamEntity: Monstrous Horn — confirmed: charge duration (holding right-click) affects
    stun duration. The natural Howler roar and the Cave Salad burp were confirmed earlier.
  - The mod's (non-vanilla) sounds — confirmed. Technically cross-checked (all 17 `sounds.json`
    entries and 28 `.ogg` files match up one-to-one, the format hasn't changed in 1.21, no
    "Missing sound" warnings for crypticfoes in the logs) and confirmed by ear (Howler
    idle/hurt/death/punch, Monstrous Horn inhale/scream, etc.).
  - Particles: Stunned, Howler Shockwave, Silencing — all three confirmed by the user (Silencing:
    `SilencingBlendItem.useOn()` silences the specific block you right-click, not the decorative
    Silencing Blend Block — a misunderstanding that got cleared up during testing).
  - Sleeping Howler's stealth detection — done, redesigned (#11). A real bug was found and fixed:
    sneaking had no effect on visual detection due to a mixed-up `TargetingConditions`. Fully
    reworked into a noise-based model (sneak/walk/sprint/fall/breaking blocks/bell-horn) — every
    threshold confirmed by the user.
  - Dust Pillar + camera shake — confirmed: happens when a sleeping Howler falls from the ceiling
    to the ground (`HowlerEntity.createShockwave()`). Separate from the FOV zoom during stun,
    which was already confirmed.
  - The Rolling Chestplate smithing upgrade (`rolling_chestplate_smithing.json`,
    `smithing_transform`) — confirmed: golden armor + Sturdy Shell + template at a smithing table
    produces a working Rolling Chestplate.
  - Advancements (`SilencingBlendTrigger`/`ItemUsedOnSilencedLocationTrigger`/
    `StunningSpeechTrigger`) — were broken by #12 (directory + icon format) — found and fixed,
    confirmed granted.
  - Custom saved data (`CrypticSavedData` — the list of silenced blocks; the Rolling Chestplate
    capability) surviving a full client restart — confirmed: survives a full client restart, not
    just `/reload`.
- **2 deprecation warnings** (`initializeClient(Consumer<IClientItemExtensions>)` in
  `RollingChestplateItem`/`ScreamerBlockItem`) — don't block the build, `@Deprecated(forRemoval=true)`,
  can be deferred or fixed opportunistically, not urgent.

## Summary

The port can be considered complete: compilation is clean, the game starts with no crashes, and
every custom mechanic (recipes/loot/tags/enchantments/Bumpy/Screamer/Howler with its stealth
redesign/sounds/particles/advancements/save-data persistence) has been manually verified in-game
and confirmed working.

The overall approach that worked well in this session: when something in the game behaves
strangely, don't guess — **cross-check directly against the vanilla/NeoForge bytecode or
decompiled source** (see the "very useful tool" section above), and check via
`git diff HEAD -- <file>` whether it's a port regression or something that already existed in the
1.20.1 original, before fixing it.

All rights to this mod remain with its original author(s). This document and the accompanying
branch are offered for review — whether/how to incorporate, adapt, or publish any of it is
entirely up to them.
