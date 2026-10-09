# Cryptic Foes: Forge 1.20.1 → NeoForge 1.21.1 — стан порту

Working directory: `C:\Projects\Cryptic-Foes-neoforge` (git worktree, гілка `neoforge-1.21.1-port`).
Оригінал на `main` у `C:\Projects\Cryptic-Foes` лишається недоторканим.

**За рішенням користувача ця сесія — не лише порт, а й доопрацювання багів та невеликі редизайни
геймплею**, у т.ч. фіксів багів, що вже існували в оригінальному Forge 1.20.1 моді. Перед будь-яким
фіксом звіряти через `git diff HEAD -- <file>`, щоб не плутати регресії порту (треба фіксити мовчки,
це нормальна частина порту) з уже наявними в оригіналі багами чи навмисними редизайнами (усе варто
позначати окремо — див. "Виправлено рантаймом" нижче, кожен пункт має тег у дужках).

## Поточний стан — коротко

- **`./gradlew compileJava` — 0 помилок, `BUILD SUCCESSFUL`.**
- **`./gradlew runClient` — гра стартує, світ створюється, гравець заходить, зберігається — без
  жодного crash-report.** (Було кілька крашів під час рантайм-тестування, усі знайдено й
  виправлено — див. "Виправлено рантаймом" нижче.)
- Ключові функції підтверджені робочими в реальній грі (не лише в логах): creative tab з іконками,
  спавн/рендер Howler, кидання/іконка Ball, картини, pathfinding мобів, Howler Scream розбиває
  скло, spectator-ефект Howler-а, крафт рецептів мода (п.8 в "Виправлено рантаймом"), зачарування
  Accelerate/Patience/Mobility коректно ексклюзивні для Rolling Chestplate в survival (creative-анвіл
  ігнорує `supported_items` для БУДЬ-якого зачарування — ванільна поведінка, не регресія порту),
  повний бойовий цикл Bumpy (п.10), редизайн шумового пробудження сплячого Howler-а (п.11 —
  sneak тепер реально рятує від зорового виявлення, як і мало бути), і досягнення мода (п.12).
- **Порт повністю протестовано вручну і завершено** — усі пункти зі списку функціонального
  тестування пройдені й підтверджені користувачем (див. "Залишилось зробити" нижче), лишається
  тільки опційне дослідницьке питання про curse.maven-залежності.

## Як перевірити

```bash
cd /c/Projects/Cryptic-Foes-neoforge
./gradlew --console=plain compileJava   # компіляція, ~секунди якщо нічого не міняли
./gradlew --console=plain runClient     # повний запуск гри з модом (GUI-вікно, ~1-2 хв до старту)
```

`build.gradle` вже має `options.compilerArgs << '-Xmaxerrs' << '10000'` — без цього javac
за замовчуванням показує максимум 100 помилок і прогрес виглядає оманливо застряглим.

Лог живого запуску пишеться туди, куди перенаправлено stdout/stderr (у цій сесії використовувався
`/tmp/runclient_output.log` через фонові Bash-виклики з `disown`, оскільки `runClient` — GUI-процес,
що не завершується сам). Crash-репорти — в `run/crash-reports/`.

## Дуже корисний інструмент для звірки API

Документація NeoForge (і офіційна, і дзеркала javadoc) **неодноразово виявлялась неточною**
для версії 21.1.242. Замість гадання — звіряти напряму з реальними артефактами:

```bash
# Реальний скомпільований jar (Minecraft+NeoForge patches, official mappings):
JAR=$(find ~/.gradle/caches/neoformruntime/intermediate_results -iname "compiledWithNeoForge_*_output.jar" | head -1)
unzip -p "$JAR" net/minecraft/world/entity/Entity.class > /tmp/Entity.class
javap -p /tmp/Entity.class | grep -i "щось"
# Для байткод-констант (напр. рядки в DeferredRegister.register("...")) — javap -c -p замість -p

# Декомпільоване vanilla-джерело (ще краще — видно повну реалізацію методів):
DECOMPJAR=$(find ~/.gradle/caches/neoformruntime/intermediate_results -iname "decompile_*_output.jar" | head -1)
unzip -p "$DECOMPJAR" net/minecraft/world/entity/Entity.java | less
```

Для nested-класів (`Foo$Bar.class`) використовувати `unzip -o -j "$JAR" 'path/Foo$Bar.class' -d /tmp/dir`.
Для neoforge-класів (не vanilla) декомпільованих джерел у цьому кеші немає — лише `.class` через
`javap` (у т.ч. `javap -c -p` для рядкових констант з байткоду, корисно для реєстраційних імен —
так знайшли, що `add_spawns` реєструється з modid `"neoforge"`, а не `"forge"`).

## Виконано під час порту (компіляційні фікси, хронологічно)

1. **Build-система** — `build.gradle`/`gradle.properties`/`settings.gradle` під ModDevGradle 2.0.142,
   NeoForge 21.1.242, `neoforge.mods.toml` (шаблон у `src/main/templates/`), `crypticfoes.mixin.json`
   без refmap, `pack_format: 34`.
2. **Реєстри** (`DeferredRegister`/`RegistryObject` → `DeferredRegister`/`DeferredHolder`) —
   Blocks/Items/Entities/Effects/Sounds/Particles/Paintings/EntityDataSerializers/CreativeTabs.
   Зачарування (`Enchantment`) стали data-driven (JSON у `data/crypticfoes/enchantment/`,
   `CrypticEnchantments` тепер тримає лише `ResourceKey`).
3. **Capabilities → Data Attachments** — `RollingCapabilityImpl`/`IRollingCapability`/
   `CrypticCapabilities` переведено на `AttachmentType`/`IAttachmentHolder`,
   `INBTSerializable` тепер з `HolderLookup.Provider` в обох методах.
4. **Networking → CustomPacketPayload** — `CrypticNetwork` + 6 пакетів переписано на
   `record ... implements CustomPacketPayload` зі `StreamCodec`.
5. **Event bus** — `net.neoforged.bus.api.SubscribeEvent` + `net.neoforged.fml.common.EventBusSubscriber`
   (без `bus=`, автовизначення). `TickEvent` розбито на `PlayerTickEvent.Post`/`LevelTickEvent.Post`.
6. **Client dist-маркери** — `net.minecraftforge.api.distmarker` → `net.neoforged.api.distmarker`
   у 9+ файлах.
7. **Mixin + AT-файл** — SRG-імена → реальні. **Важливо:** розширення видимості методу в AT
   (`protected`→`public`) вимагає розширити ЙОГО Ж і в усіх підкласах, що перевизначають метод,
   інакше падає компіляція самого vanilla (не мода!) з "attempting to assign weaker access privileges".
   Так було з `Level.getEntities()` — довелось додати AT ще на `ClientLevel`/`ServerLevel`.
8. **Частинки** — `ParticleType` став abstract (`codec()`+`streamCodec()`), `VertexConsumer` API
   змінився повністю.
9. **Advancement-тригери** — `SimpleCriterionTrigger<T extends SimpleInstance>`, `TriggerInstance`
   тепер record з Codec, ID реєструється через `DeferredRegister<CriterionTrigger<?>>` на
   `Registries.TRIGGER_TYPE` (не через конструктор).
10. **Армор/data components** — `ArmorMaterial` став record у `Registries.ARMOR_MATERIAL` (durability
    прибрано з матеріалу, тепер на `Item.Properties().durability(n)`), текстура армору тепер за
    конвенцією `textures/models/armor/<name>_layer_1.png`, `Model.renderToBuffer`/`ModelPart.render`
    тепер приймають один packed `int color` замість 4 float (r,g,b,a) — конвертація через
    `FastColor.ARGB32.colorFromFloat(...)`.
11. **CrypticClientUtil/CrypticUtil** — повний рескрайб `VertexConsumer` (`vertex→addVertex`,
    `.color→.setColor`, `.uv→.setUv`, `.overlayCoords→.setOverlay`, `.uv2→.setLight`, `.endVertex()`
    прибрано зовсім). `Advancement`→`AdvancementHolder`, `Entity.changeDimension(DimensionTransition)`
    (новий API сам робить entity recreation), `Player.disableShield()` без аргументів.
12. **AbstractAnimatableCreature/Monster** — `defineSynchedData(Builder)`, `canBreatheUnderwater()`
    став `final` (керується тегом `EntityTypeTags.CAN_BREATHE_UNDER_WATER`, override видалено —
    жоден конкретний entity в моді не WATER-класифікований, тож поведінково нічого не зламано),
    клас `MobType` видалено повністю, `BlockPathTypes`→`PathType`, `ForgeMod.SWIM_SPEED`→
    vanilla `Attributes.WATER_MOVEMENT_EFFICIENCY`.
13. **MonstrousHornItem** — `ItemStack.getTag()/getOrCreateTag()` видалено повністю з гри;
    6 полів переведено на `DataComponents.CUSTOM_DATA` через
    `stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()` (читання) і
    `CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> ...)` (запис).
    `Item.getUseDuration(ItemStack)`→`getUseDuration(ItemStack, LivingEntity)`.
14. **ScreamerBlockItem** — `IClientItemExtensions` пакет.
15. **`NoSpin*PathNavigation` (3 файли)** — `BlockPathTypes`→`PathType`, `NodeEvaluator.getBlockPathType(...)`
    →`getPathType`/`getPathTypeOfMob(PathfindingContext, ...)` (потрібен `new PathfindingContext(this.level, this.mob)`),
    `BlockStateBase.isPathfindable(Level, BlockPos, PathComputationType)`→`isPathfindable(PathComputationType)`
    (без level/pos). **Див. також пункт нижче в "Виправлено рантаймом" — тут була ще прихована NPE.**
16. **`MobEffect`→`Holder<MobEffect>`** — `CrypticEffects.STUNNED.get()` (raw `MobEffect`) замінено на
    `CrypticEffects.STUNNED` (сам `DeferredHolder` вже є `Holder<MobEffect>`) скрізь, де викликається
    `hasEffect`/`removeEffect`/`new MobEffectInstance(...)`.
17. **`SynchedEntityData.define()`→builder** — усі рештки старого `defineSynchedData()` (без builder)
    переведено на `defineSynchedData(Builder builder)` + `builder.define(...)`. **Важливо:** якщо
    найближчий конкретний предок у ланцюгу успадкування НЕ реалізує `defineSynchedData(Builder)`
    (тобто ваш клас — перший конкретний implementer, напр. `HowlerScreamEntity extends ThrowableProjectile`,
    `BallEntity extends Projectile`, `AbstractOwnableEntity extends Entity`) — **не можна** викликати
    `super.defineSynchedData(builder)`, бо в `Entity` цей метод `abstract` і виклик впаде з
    "abstract method ... cannot be accessed directly". Викликати `super.xxx()` можна лише коли є
    конкретний предок (напр. `AbstractAnimatableCreature extends PathfinderMob` — `PathfinderMob`→
    `Mob`→...→десь по ланцюгу є конкретна реалізація).
18. **Packed-color рендеринг (моделі + рендерери)** — `HierarchicalBlockModel`, `ScreamerModel`,
    `HowlerHeadModel`, `HowlerModel`, `BumpyModel`, `BallModel`: `renderToBuffer(...,float r,g,b,a)`→
    `renderToBuffer(...,int color)`. Відповідно й виклики в рендерерах (`ScreamerRenderer`,
    `CrypticSkullRenderer`, `BallRenderer`, `HowlerLayer`, `GlowingLayer`) переведено на
    `FastColor.ARGB32.colorFromFloat(alpha, red, green, blue)` — **порядок аргументів (a,r,g,b), не (r,g,b,a)!**
19. **`BlockBehaviour.Properties.copy(Block)`** видалено → `ofLegacyCopy(Block)` (точний behavioral
    еквівалент старого `.copy()`, позначено `@Deprecated` але це саме те, що треба; `ofFullCopy` копіює
    ще й light/redstone/spawn-related поля, які раніше `.copy()` не чіпав — НЕ використовувати
    `ofFullCopy` як заміну без причини). Торкнулось `CrypticBlocks`, `ScreamerBlock`, `WeightBlock`.
20. **`BaseEntityBlock`/`HorizontalDirectionalBlock`/`Block` тепер вимагають `codec()`** —
    `protected MapCodec<? extends X> codec() { return CODEC; }`, де `CODEC = simpleCodec(Ctor::new)`
    (для блоків без публічного конструктора з `Properties` — лямбда `properties -> new X()`,
    ігноруючи параметр, якщо клас сам хардкодить свої `Properties`, як `ScreamerBlock`).
21. **`INBTSerializable<T>`** — `T serializeNBT(Provider)` / `void deserializeNBT(Provider, T)`
    (обидва методи тепер приймають `HolderLookup.Provider` першим/другим аргументом).
22. **`SkullBlock.Type`/`StringRepresentable`** вимагає `getSerializedName()`.
23. **`SavedData.save(CompoundTag)`→`save(CompoundTag, HolderLookup.Provider)`**, і
    **`DimensionDataStorage.computeIfAbsent`** тепер приймає єдиний `SavedData.Factory<T>`
    (record: `Supplier<T> constructor`, `BiFunction<CompoundTag,Provider,T> deserializer`,
    опційно `DataFixTypes`) замість окремих `Function`+`Supplier`+ім'я.
24. **`NbtUtils.readBlockPos`** тепер `readBlockPos(CompoundTag, String key): Optional<BlockPos>`
    (читає `IntArrayTag` напряму за ключем, не вкладений `CompoundTag`). `writeBlockPos(BlockPos): Tag`
    не змінився (як і раніше повертає `IntArrayTag`) — якщо позиції зберігаються в `ListTag` (не як
    поле в батьківському compound), доводиться парсити `IntArrayTag` вручну
    (`((IntArrayTag) listTag.get(i)).getAsIntArray()`), бо новий keyed API тут не підходить.
25. **`Minecraft.getPartialTick()`** видалено → `MC.getTimer().getGameTimeDeltaPartialTick(false)`.
26. **`EntityDataSerializer.simple(...)`** видалено → `EntityDataSerializer.forValueType(StreamCodec<ByteBuf,T>)`,
    codec через `StreamCodec.of(encoder, decoder)`.
27. **`BlockEntity.load(CompoundTag)`** видалено → `loadAdditional(CompoundTag, HolderLookup.Provider)`
    (і `saveAdditional` теж тепер з `Provider` другим аргументом — легко пропустити, бо стара
    1-аргументна версія з `@Override` не падає одразу видимою помилкою, а просто тихо перестає
    бути перевизначенням).
28. **`Holder<SoundEvent>.get()`** не існує → `.value()`. **Увага:** не всі поля `SoundEvents.*`
    однакового типу — частина `SoundEvent` напряму (`BELL_BLOCK`), частина `Holder.Reference<SoundEvent>`
    (`NOTE_BLOCK_BELL`) — звіряти через javap перед вибором `.value()` vs без нього.
29. **`LivingDamageEvent`** розбито на `.Pre`/`.Post`. Щоб змінювати шкоду (аналог старого
    `setAmount`/`getAmount`) — підписуватись саме на `LivingDamageEvent.Pre`, методи
    `getNewDamage()`/`setNewDamage(float)`.
30. **`ItemStack.hurtAndBreak(int, LivingEntity, Consumer<LivingEntity>)`** видалено → або
    `hurtAndBreak(int, LivingEntity, EquipmentSlot)` (робить `onEquippedItemBroken` сама, рекомендовано —
    `LivingEntity.getSlotForHand(InteractionHand)` конвертує руку в слот), або низькорівневий
    `hurtAndBreak(int, ServerLevel, ServerPlayer/LivingEntity, Consumer<Item>)`.
    `LivingEntity.broadcastBreakEvent(InteractionHand)` видалено повністю, замінено на
    `onEquippedItemBroken(Item, EquipmentSlot)`.
31. **`BuildCreativeModeTabContentsEvent.getEntries()`** видалено — подія сама тепер
    `CreativeModeTab.Output` (`event.insertAfter/insertBefore/insertFirst(ItemStack, ItemStack, TabVisibility)`
    напряму на event, той самий порядок аргументів що й старий `MutableHashedLinkedMap.putAfter/putBefore`).
32. **`Mob.getMeleeAttackRangeSqr(LivingEntity): double`** видалено →
    `isWithinMeleeAttackRange(LivingEntity): boolean`. Щоб зберегти стару логіку (порівняння
    відстані в квадраті), обчислювати `rangeSqr` як раніше і порівнювати з `this.distanceToSqr(pEntity)`
    замість переходу на bounding-box-based `getAttackBoundingBox()`.
33. **`LivingEntity.setMaxUpStep(float)`** видалено → степ-хайт тепер атрибут `Attributes.STEP_HEIGHT`,
    додавати в `createAttributes()` (`.add(Attributes.STEP_HEIGHT, 1.0F)`), не в конструкторі.
    `Mob.getStepHeight()` теж видалено → `LivingEntity.maxUpStep()` (getter, враховує атрибут).
34. **`MobEffect.applyEffectTick(LivingEntity, int)`** тепер повертає `boolean` (не `void`) —
    `true` = ефект продовжує тікати. **`isDurationEffectTick(int, int)`** перейменовано на
    `shouldApplyEffectTickThisTick(int duration, int amplifier)` (та сама сигнатура/семантика).
35. **`Entity.getGravity()` став `final`** → перевизначати треба `protected double getDefaultGravity()`
    (повертає `double`, не `float`; `getGravity()` викликає її сама, зовнішні виклики `this.getGravity()`
    не чіпати).
36. **`LivingEntity.dropCustomDeathLoot(DamageSource, int pLooting, boolean)`** →
    `dropCustomDeathLoot(ServerLevel, DamageSource, boolean)` — `pLooting` (int, looting-рівень)
    прибрано повністю, доданий `ServerLevel` першим параметром.
37. **Нортер-портал/end-gateway тепер повністю block-driven** — `Entity.handleInsidePortal(BlockPos)`
    і статичні `TheEndGatewayBlockEntity.canEntityTeleport/teleportEntity` видалені. Vanilla-блоки
    (`NetherPortalBlock`/`EndGatewayBlock`) самі викликають `entity.setAsInsidePortal(block, pos)` у
    своєму `entityInside(...)` **для БУДЬ-ЯКОГО entity** (в т.ч. кастомних) щотика автоматично —
    кастомним entity (`BallEntity`) більше НЕ треба нічого детектити чи тригерити самим у `tick()`,
    досить просто прибрати весь відповідний блок коду.
38. **`net.minecraftforge.event.ForgeEventFactory.onProjectileImpact`** → NeoForge-еквівалент
    `net.neoforged.neoforge.event.EventHooks.onProjectileImpact(Projectile, HitResult)`.
39. **`ItemStack.of(CompoundTag)`/`.hasTag()`** видалені → `ItemStack.parseOptional(Provider, CompoundTag)`
    (читання, повертає порожній stack при невдачі) і `!stack.isComponentsPatchEmpty()` (чи є
    нестандартні data components — заміна старої перевірки "чи є NBT"). Запис: `stack.save(new CompoundTag())`
    → `stack.save(this.registryAccess())` (повертає `Tag`, `registryAccess()` реалізує
    `HolderLookup.Provider` для будь-якого `Entity`).
40. **`PaintingVariant`** тепер `record(int width, int height, ResourceLocation assetId)` — третій
    аргумент обов'язковий, використано ту саму `ResourceLocation`, що й для `ResourceKey` реєстрації
    (`mountain_holder`/`dwellers`/`resin`).

## Виправлено рантаймом (знайдено ТІЛЬКИ через реальний запуск гри — компілятор цього не ловить)

Усі пункти нижче **підтверджені виправленими в реальній грі** (не лише "має спрацювати логічно").

1. **`PaintingVariant` — data-driven registry, старий `DeferredRegister`-підхід не працює.**
   `PaintingVariant` став data-driven в 1.21 (як і `Enchantment`, п.2 вище): код-зареєстрована
   holder-сутність не потрапляє в `RegistryAccess`, що будується з data pack'ів при створенні світу
   → `IllegalStateException: Missing element ResourceKey[minecraft:painting_variant/...]` при
   відкритті інвентарю. Фікс: переведено на JSON (`data/crypticfoes/painting_variant/*.json`),
   `CrypticPaintings.java` тепер тримає лише `ResourceKey` (як `CrypticEnchantments`).
   **Одиниці виміру:** `width`/`height` у новому форматі — це **БЛОКИ** (валідація `[1;16]`), не
   пікселі, як у старому `new PaintingVariant(pixelW, pixelH)`. Конвертація: `blocks = pixels / 16`
   (стара `new PaintingVariant(64, 48)` → `{"width":4,"height":3}`; звірено з ванільним
   `backyard.json`). Сама текстура (PNG) залишається в пікселях — не чіпати картинку, лише числа.
2. **Краш при спробі взяти картину з creative tab в інвентар** —
   `DecoderException: Missing id for entity in: {variant:{...}}` при `set_creative_mode_slot`.
   `CrypticCreativeTabs.createPainting()` будував `DataComponents.ENTITY_DATA` лише з полем
   `variant`, без обов'язкового `"id"` (тип entity). Фікс за зразком vanilla
   `CreativeModeTabs.generatePresetPaintings`: `RegistryOps` замість голого `NbtOps.INSTANCE` +
   `.update(tag -> tag.putString("id", "minecraft:painting"))`.
3. **NPE-краш сервера під час ходьби мобів** (`NoSpinGroundPathNavigation`/Water/Flying) —
   `NullPointerException: "this.mob" is null` у vanilla `WalkNodeEvaluator.getPathTypeWithinMobBB`.
   **Регресія самого vanilla API**: `NodeEvaluator.getPathTypeOfMob(...)` в 1.21 покладається на
   внутрішні поля `NodeEvaluator.mob`/`entityWidth/Height/Depth`, валідні лише між `prepare()`/
   `done()` (всередині активного `findPath()`), а наш код викликав це з `followThePath()` (щотик
   під час руху по вже знайденому шляху) — поза цим вікном `this.mob` завжди `null`. В 1.20.1
   еквівалент (`getBlockPathType(Level,x,y,z,Mob)`) обчислював розміри свіжо з параметра, не з
   кешу. Фікс: власна реалізація `getPathTypeOfMob(context,x,y,z)` у кожному з 3 nav-файлів
   через завжди-валідний `PathNavigation.this.mob` + безпечний `nodeEvaluator.getPathType(...)`.
4. **Іконка `Ball` в інвентарі повністю невидима (прозора)**, хоча предмет існує/кидається/має
   тултіп. Причина: vanilla `ItemRenderer.renderQuadList` (1.21) тепер витягує альфа-канал з
   tint-кольору (`FastColor.ARGB32.alpha(color)`) — той самий клас регресій, що й packed-color
   для `Model.renderToBuffer` (п.18). `ClientEventHandler.onRegisterItemColors` повертав голий
   `0xFFFFFF` = `0x00FFFFFF` = **альфа 0** (повністю прозоро); у 1.20.1 рендер альфу з tint
   ігнорував, тому не було видно. `DyedItemColor.getOrDefault(stack, fallback)` не рятує — сам
   метод обгортає ЗНАЙДЕНИЙ dye-колір в `opaque()`, але fallback-значення повертає як є. Фікс:
   `0xFFFFFF`→`0xFFFFFFFF` в обох гілках. `BallRenderer.java` з такою ж
   `DyedItemColor.getOrDefault(stack, 0xFFFFFF)` НЕ постраждав — там кольори витягуються вручну
   побітово (тільки R/G/B) і альфа задається окремо явно через `colorFromFloat(1.0F, ...)`.
   **Якщо з'являться нові кастомні `ItemColor`/tint-реєстрації — перевіряти на цей самий патерн.**
5. **[БАГ ОРИГІНАЛЬНОГО МОДА, не порту]** Спектаторський ефект Howler-а
   (`CrypticEntityEffect.shouldShowEntityEffect()`) ніколи не міг спрацювати — підтверджено через
   `git diff HEAD` (код побайтово незмінний відносно 1.20.1). Коли гравець в spectator mode
   "вселяється" в Howler-а, `MC.cameraEntity` стає самим Howler-ом, а `this.minecraft.player` —
   окрема сутність власного гравця. Стара перевірка `isFirstPersonPlayer(this.minecraft.player)`
   вимагала `player.equals(cameraEntity)`, що завжди `false` саме тоді, коли інша умова
   (`currentEffect().getName().equals("howler_dummy.json")`) — `true`. Умови були взаємовиключні,
   ефект не міг увімкнутись НІКОЛИ. Фікс: перевіряти `this.minecraft.cameraEntity` замість
   `this.minecraft.player`. Підтверджено користувачем: тепер екран темніє, живі сутності яскраво
   підсвічуються — саме той ефект з `howler.fsh`.
6. **[КРИТИЧНА РЕГРЕСІЯ ПОРТУ] Усі ВЛАСНІ теги мода мовчки НІКОЛИ не завантажувались.** Знайдено
   через дебаг "Howler Scream не розбиває скло на 5-6 блоках". Корінь: vanilla перейменував
   tag-директорії реєстрів з множини на однину в 1.21 (`Registries.tagsDirPath() = "tags/" +
   registryKey.path()`, а `BLOCK.path()="block"`, `ITEM.path()="item"`, `ENTITY_TYPE.path()=
   "entity_type"` — усі однина). Наші теги лишились у старих 1.20.1-множинних папках і просто
   НЕ МАТЧИЛИСЬ жодному реальному tag dir — мовчки ігнорувались (Minecraft не вважає невідому
   папку помилкою, тому жодного краху не було). Перенесено:
   - `data/crypticfoes/tags/blocks/breakable_by_scream.json` → `tags/block/...`
   - `data/crypticfoes/tags/items/burp_foods.json` → `tags/item/...`
   - `data/crypticfoes/tags/entity_types/resist_to_stun.json` → `tags/entity_type/...`
   - `data/minecraft/tags/blocks/mineable/pickaxe.json`, `needs_iron_tool.json`, `slabs.json` →
     `data/minecraft/tags/block/...` (vanilla tag override — тепер Screamer/Weight Block справді
     вимагатимуть кирку/залізний інструмент)

   `data/crypticfoes/tags/enchantment/...` і `data/minecraft/tags/painting_variant/...` вже були
   правильні (ці два registry завжди мали однинну назву, навіть у 1.20.1).
   **Підтверджено користувачем:** Howler Scream тепер розбиває скло на 5-6 блоках, `burp_foods`
   (Cave Salad "burp") працює, `resist_to_stun` працює (Howler ігнорує stun від `/effect`),
   pickaxe-вимога працює (швидкість копання Screamer/Weight Block відповідає кирці). Дроп самого
   Screamer при цьому НЕ падав — виявилось окремою проблемою з loot table, див. п.9 нижче,
   не пов'язано з тегами.
7. **Namespace `forge:`→`c:`/`neoforge:`** (окрема від #6 проблема — це про namespace, не про
   назву папки): `data/forge/tags/items/heads.json`→`data/c/tags/item/heads.json`;
   `data/crypticfoes/forge/biome_modifier/{add_bumpy,add_howler}.json`→
   `data/crypticfoes/neoforge/biome_modifier/...` (registry key `neoforge:biome_modifier`,
   підтверджено байткодом `NeoForgeMod.class`) + всередині `"type": "forge:add_spawns"` →
   `"neoforge:add_spawns"` (підтверджено байткодом — `BIOME_MODIFIER_SERIALIZERS.register(
   "add_spawns", ...)` реєструється з modid `"neoforge"`); `breakable_by_scream.json` заодно
   отримав нові теги замість неіснуючих `forge:stained_glass`/`forge:glass/colorless` →
   `#c:glass_panes` + `#c:glass_blocks` (перевірено вміст `c:glass_blocks.json` — покриває
   і звичайне, і кольорове скло). **Компіляція/завантаження реєстрів підтверджено без помилок,**
   функціонально biome_modifier (природний спавн Bumpy/Howler) окремо не тестовано.
8. **Усі 8 кастомних рецептів мода мовчки НІКОЛИ не завантажувались + сам формат result застарів.**
   Той самий клас регресії, що й п.6 (tags): `data/crypticfoes/recipes/*.json`
   (множина) лежали в неіснуючій для 1.21 директорії — vanilla datapack-шлях для рецептів тепер
   однина, `data/<namespace>/recipe/...` (підтверджено розпакуванням `minecraft_1.21.1_client.jar`:
   `data/minecraft/recipe/iron_pickaxe.json`, папки `recipes/` там немає). `RecipeManager` мовчки
   ігнорував невідому папку (як і з тегами) — лічильник `Loaded 1290 recipes` = рівно
   ванільна кількість мінус один, без жодного нашого рецепта, без помилок у логах. Фікс:
   `git mv data/crypticfoes/recipes data/crypticfoes/recipe`. Окремо (не пов'язано з папкою) —
   поле `result` теж змінило формат: `{"item": "..."}`→`{"id": "..."}` (звірено з тим самим
   `iron_pickaxe.json` — інгредієнти `key`/`ingredients`/`addition`/`base`/`template` й далі
   `"item"`, змінився лише top-level `result`). Виправлено в усіх 8 файлів.
   **Підтверджено користувачем: крафт працює.**
9. **Усі loot table мода (5 блоків + 2 entity) мовчки НІКОЛИ не завантажувались + одна функція
   видалена з гри.** Знайдено через "Screamer не дає дроп навіть діамантовою киркою" (сам тег
   `mineable/pickaxe` при цьому працював коректно — швидкість копання відповідала кирці, тобто
   тег-фікс п.6 не винен). Той самий клас регресії, що й п.6 (tags) і п.8 (recipes): каталог був
   `data/crypticfoes/loot_tables/*` (множина) — vanilla-шлях в 1.21 однина, `data/<namespace>/
   loot_table/...` (підтверджено `minecraft_1.21.1_client.jar`: є `data/minecraft/loot_table/...`,
   папки `loot_tables/` немає). Фікс: `git mv data/crypticfoes/loot_tables data/crypticfoes/loot_table`.
   Окремо (не пов'язано з папкою) — `entities/bumpy.json` і `entities/howler.json` (дроп Sturdy
   Shell / Howler Membrane при вбивстві) використовували функцію `"function": "minecraft:looting_enchant"`,
   якої в 1.21 **більше не існує взагалі** (перевірено байткодом `LootItemFunctions.class` —
   зареєстровано лише `"enchanted_count_increase"`, `"looting_enchant"` відсутній повністю; це не
   перейменування-з-аліасом, стара назва просто невалідна). Новий формат вимагає явного поля
   `"enchantment"` (раніше Looting був захардкоджений): `{"enchantment": "minecraft:looting",
   "function": "minecraft:enchanted_count_increase", "count": {...}}`. `blocks/*.json` (screamer,
   weight_block, howler_head, howler_membrane_block, silencing_blend_block) цієї функції не
   використовували — постраждали тільки від проблеми з каталогом, самі по собі вже були в
   правильному форматі.
   **Підтверджено користувачем: усі дропи (Screamer/Weight Block/Bumpy/Howler) працюють.**
10. **[ВИПРАВЛЕНО, регресія порту — виправлено первинне трактування нижче] `EventHandlerForge.onShieldBlock`
    оглушував Bumpy на БУДЬ-яке влучання по гравцю, а не лише на реальний блок щитом.** Підтверджено
    через `git diff`, що `EventHandlerForge.java` (сам файл мода) байтово ідентичний 1.20.1-оригіналу
    — **але це ввело в оману**: діагноз "баг оригінального мода" був неправильним, автор мода
    (`min2222`) вказав на це в GitHub Issue. Насправді змінилась семантика самої ванільної/Forge-хук
    події між лоадерами:
    - **Forge 1.20.1** (`LivingEntity#hurt`, цитата автора): `ForgeHooks.onShieldBlock(...)`
      викликається лише всередині `if (pAmount > 0.0F && this.isDamageSourceBlocked(pSource))` —
      тобто подія `ShieldBlockEvent` **фізично не постилась**, якщо блок не спрацював насправді.
      Javadoc класу підтверджує: "fired when an entity successfully blocks with a shield". Тому
      оригінальний обробник (без перевірки "чи заблоковано") був повністю коректним для 1.20.1.
    - **NeoForge 1.21.1** (патчений `LivingEntity.hurt()`): хук `CommonHooks.onDamageBlock(...)`
      тепер викликається **безумовно** на будь-який `amount > 0.0F`, а "чи справді заблоковано" —
      лише початкове значення всередині `event.getBlocked()`, яке відповідальність обробника
      перевірити самому.

    Тобто це **реальна регресія порту** (тиха зміна поведінки вбудованого хука між лоадерами, не
    баг мода) — просто непомітна, бо файл мода не змінювався. Фікс лишається той самий і досі
    коректний: `if(entity instanceof BumpyEntity bumpy && event.getBlocked())`.
    **Підтверджено користувачем:** блок щитом оглушує Bumpy; без блоку гравець просто отримує урон
    (як і має бути) — повний бойовий цикл (провокація → кружляння → ривок → блок щитом → оглушення
    → вразливість → дроп) працює від початку до кінця. **Урок:** "код мода байтово незмінний" —
    недостатня підстава вважати щось "багом оригіналу"; треба звіряти семантику самого ванільного/
    Forge-хука між версіями лоадера, а не лише diff файлу мода.
11. **[РЕДИЗАЙН, за рішенням користувача, не баг-фікс] Сплячий Howler бачив гравця й прокидався
    від зору незалежно від sneak — тепер прокидається лише від шуму.** Знайдено користувачем під час
    тестування Silencing Blend: гравець крадькома все одно будив Howler-а впритул, хоча заглушення
    блоків мало б рятувати від пробудження. Корінь (не порт-регресія — код байтово ідентичний
    1.20.1): `targetSelector`-goal Howler-а перевизначає `findTarget()` і використовує голий
    `TargetingConditions.DEFAULT` (без `.range(...)`) ЗАМІСТЬ уже готового поля `this.targetConditions`
    (яке базовий конструктор `NearestAttackableTargetGoal` сам налаштовує з range — саме через
    нього в ванілі й працює sneak-детекція, `LivingEntity.getVisibilityPercent()` дає `×0.8` при
    sneak, але спрацьовує лише коли `range > 0`). Схоже на банальну помилку автора (переплутана
    змінна), а не свідоме рішення.

    За явним запитом користувача (а не просто виправлення `range`) — повний редизайн пробудження
    сплячого Howler-а на суто шумову модель:
    - **Зорове виявлення під час сну вимкнено повністю** — `canUse()` в `targetSelector`-goal тепер
      повертає `false`, поки `isHowlerSleeping()` (`HowlerEntity.java`, `registerGoals()`). Після
      пробудження (`isHowlerSleeping()==false`) звичайна бойова логіка (пряма видимість, без
      обмеження дальності — так само, як в оригіналі) не змінена.
    - **Триярусна система шуму** (усе перевірено й підтверджено користувачем):
      - **Гучний ярус, 12 блоків, sneak не рятує:** біг (sprint) — перевіряється щотик у
        `HowlerEntity.tick()` серед сплячого-стану; ламання блоку (`BlockEvent.BreakEvent`, новий
        обробник `EventHandlerForge.onBlockBreak`); падіння з висоти **>3 блоків** (з реальною
        шкодою й звуком) — `LivingFallEvent`, новий обробник `onLivingFall`, поріг `event.getDistance()
        > 3.0F` (той самий `Attributes.SAFE_FALL_DISTANCE`, що й у ванільному розрахунку шкоди).
        **Важливо:** `LivingFallEvent` сам по собі спрацьовує на БУДЬ-яке падіння (навіть 1 блок,
        включно зі звичайним стрибком) — поріг `>3.0F` довелось додати вручну, інакше кожен стрибок
        будив Howler-а.
      - **Тихий ярус, 6 блоків, лише БЕЗ sneak:** звичайна ходьба (перевірка
        `getDeltaMovement().horizontalDistanceSqr() > 1.0E-4`); малі стрибки/падіння **≤3 блоків**
        (той самий `onLivingFall`, `else if(!player.isDiscrete())` гілка з радіусом 6 замість 12).
      - **Sneak (`player.isDiscrete()`) — ніколи не будить**, на будь-якій відстані, для всіх
        трьох тригерів вище.
      - **Дзвін/ріжок (`onPlayLevelSoundAtPosition`/`AtEntity`) — без змін**, 40 блоків крізь стіни,
        заглушені блоки (`Silencing Blend`) і далі рятують саме від цього шляху.
    **Підтверджено користувачем:** усі пороги (sneak ніколи не будить; звичайний рух — 6 блоків;
    біг/ламання блоків/падіння з 4+ блоків зі звуком і шкодою — 12 блоків; малі стрибки/падіння
    1-3 блоки прирівняні до ходьби, теж 6 блоків) працюють точно як задумано.
12. **Усі 5 кастомних досягнень мода мовчки НІКОЛИ не завантажувались + поле `icon` застаріле.**
    Той самий клас регресії, що й п.6/п.8/п.9 (четвертий раз той самий патерн): каталог був
    `data/crypticfoes/advancements/*` (множина) — vanilla-шлях в 1.21 однина, `data/<namespace>/
    advancement/...` (підтверджено `minecraft_1.21.1_client.jar`: `data/minecraft/advancement/...`,
    папки `advancements/` там немає). Фікс: `git mv data/crypticfoes/advancements
    data/crypticfoes/advancement`. Окремо (не пов'язано з папкою) — поле `display.icon` теж
    змінило формат: `{"item": "..."}`→`{"id": "..."}` (звірено з ванільним
    `spyglass_at_parrot.json` — той самий `item`→`id` патерн, що й у п.8 для рецептів). Виправлено
    в усіх 5 файлів. Тригер-код (`*.trigger(player, ...)` виклики в `SilencingBlendItem`,
    `MonstrousHornItem`, `EventHandlerForge`) сам по собі був коректний — просто жодне досягнення
    не існувало, щоб його "слухати". **Підтверджено користувачем: досягнення видаються.**

## Помічені, але НЕ баги (нешкідливі, підтверджено)

- **Stunned-ефект показав "00:00" і не зникав.** Одноразово спостережено користувачем; сталось точно
  в момент перемикання survival→creative під час отримання ефекту. При повторній перевірці (без
  зміни режиму гри) ефект коректно тримається 8 сек (природний рик Howler-а) і зникає вчасно —
  **не відтворюється**, ймовірно артефакт саме зміни gamemode, а не баг самого ефекту. Якщо
  повториться БЕЗ зміни режиму гри — розслідувати `StunnedEffect`/`HowlerScreamEntity` глибше.
- Камера "наближається" (звужується FOV) і не можна атакувати/використовувати предмети, поки триє
  Stunned — **навмисно**, `ClientEventHandlerForge.onComputeFovModifier`
  (`fov - 0.5F`) і `onInteractionKeyMappingTriggered` (`setCanceled(true)`). Підтверджено користувачем.
- `Shader crypticfoes:entity could not find uniform named InSize` / те саме для
  `crypticfoes:howler` — JSON декларує стандартні uniforms (`ProjMat`/`InSize`/`OutSize`) за
  конвенцією, а конкретні `.fsh` їх не використовують (лише семплери) → GLSL-компілятор викидає
  невживані uniform'и, Minecraft про це попереджає, нічого не ламається. **Підтверджено через
  `git diff` — усі 4 shader-файли побайтово ідентичні оригіналу 1.20.1, тобто це не регресія
  порту.** (Не плутати з окремим реальним багом spectator-ефекту, п.5 вище, — то була проблема в
  Java-логіці умови, а не в цьому warning.)
- `Missing sound for event: minecraft:item.goat_horn.play` / `minecraft:entity.goat.screaming.horn_break`
  — це ВАНІЛЬНІ sound-івенти (не з мода). Причина не досліджена, не встигли перевірити чи це було
  й в оригіналі на Forge 1.20.1. Низький пріоритет.

## Залишилось зробити

- **curse.maven-залежності** (Farmer's Delight, Gallery, Blueprint, Supplementaries, Selene) —
  закоментовані в `build.gradle` (рядки 102-109) з TODO. **Досліджено:** жоден з 5 модів фактично
  НЕ використовується в коді — перевірено `grep` по всьому `src/main/java` + ресурсах/шаблонах,
  єдине згадування — рантайм-перевірка `ModList.get().isLoaded("farmersdelight")` у
  `CaveSaladItem.getMaxStackSize()`, яка не потребує compile-time залежності взагалі. Мод уже
  збирається (`BUILD SUCCESSFUL`) без цих 5 залежностей. Залишено закоментованим навмисно (рішення
  користувача) на майбутнє, не через блокер — можна закрити пункт зовсім, якщо ніхто не планує
  повертати цю інтеграцію.
  **Перевірено (веб-пошук, 2026-07-28): усі 5 модів МАЮТЬ білди під NeoForge 1.21.1** — старі
  file-ID в закоментованих рядках (`6917255` тощо) прив'язані до Forge 1.20.1 і не підійдуть,
  номер проєкту (`farmers-delight-398521` тощо) лишається той самий, потрібен лише новий file-ID:
  - [Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8001010) —
    1.3.0/1.3.2
  - [Gallery](https://www.curseforge.com/minecraft/mc-mods/gallery) — 2.0.1
  - [Blueprint](https://www.curseforge.com/minecraft/mc-mods/blueprint/files/6449863) — 8.1.1
  - [Supplementaries](https://www.curseforge.com/minecraft/mc-mods/supplementaries/files/7662685) —
    3.5.22+
  - [Selene](https://www.curseforge.com/minecraft/mc-mods/selene/files/7918153) — перейменований на
    **Moonlight Lib**, той самий проєкт/slug `selene`, 2.29.30
- **Ширше функціональне тестування в грі** (нічого з цього конкретно НЕ перевірялось руками):
  - ~~`burp_foods`/`resist_to_stun`/pickaxe-mineable~~ — **готово.** Всі три підтверджено користувачем
    (див. п.6). Дроп Screamer/Weight Block/Bumpy/Howler окремо був зламаний через loot table —
    **знайдено й виправлено (п.9), підтверджено користувачем, що дропи тепер працюють.**
  - ~~Природний спавн Bumpy (badlands) / Howler (печери, Y<0)~~ — **готово.** Обидва підтверджено
    користувачем. Howler перевірено тимчасовим підняттям `weight` (30→5000) в
    `add_howler.json` для швидкого відтворення — вагу після тесту повернули на 30. **Пізніше, за
    рішенням користувача, постійно знижено до 10** (≈1.9% вибору монстра на рівнині проти ≈5.5% при
    30, рівень ендермена; розрахунок: вага / (515 + вага), де 515 — сума ванільних monster-ваг
    рівнини). Це єдина навмисна зміна балансу відносно оригіналу.
  - ~~Зачарування (Patience/Accelerate/Mobility)~~ — **готово.** Підтверджено користувачем: коректно
    накладаються лише на Rolling Chestplate в survival, ефекти реально діють під час roll (принаймні
    Mobility підтверджено явно; Accelerate/Patience — ефекти змінюються, окремо по рівнях не звірялись
    число-в-число, але механіка працює). Це заразом підтверджує й саму Capability Rolling
    (dash/roll) — вона активно спрацьовувала під час цих тестів.
  - ~~BumpyEntity (бій/анімації)~~ — **готово.** Повний бойовий цикл підтверджено користувачем:
    день/ніч агресія, провокація 3 ударами, груповий агро, кружляння, ривок, невразливість поза
    stun (лише "здригається"), блок щитом → оглушення → вразливість → дроп. Заразом знайдено й
    виправлено реальну регресію порту, спершу помилково діагностовану як баг оригіналу (п.10 вище,
    виправлено діагноз після фідбеку автора мода).
  - ~~ScreamerBlockEntity~~ — **готово.** Підтверджено користувачем: базовий редстон-імпульс
    (звук → частинка shockwave → відштовхування) і заряджений режим (влучання Howler Scream-ом →
    наступний імпульс додатково оглушує) обидва працюють.
  - ~~HowlerScreamEntity: Monstrous Horn~~ — **готово.** Підтверджено користувачем: тривалість
    зарядки ПКМ впливає на тривалість оглушення. Природний рик Howler-а й Cave Salad burp вже
    підтверджено раніше.
  - ~~Звуки мода (не ванільні)~~ — **готово.** Технічно звірено (усі 17 `sounds.json`-записів і 28
    `.ogg`-файлів відповідають одне одному, формат не змінювався в 1.21, жодного "Missing sound"
    в логах для crypticfoes) і підтверджено на слух користувачем (Howler idle/hurt/death/punch,
    Monstrous Horn inhale/scream тощо).
  - Партикли: ~~Stunned~~, ~~Howler Shockwave~~, ~~Silencing~~ — усі три **готово**, підтверджено
    користувачем (Silencing: `SilencingBlendItem.useOn()` заглушує саме той блок, по якому клацнув
    ПКМ, — не декоративний Silencing Blend Block, з'ясували непорозуміння в процесі тесту).
  - ~~Стелс-детекція сплячого Howler-а~~ — **готово, редизайн (п.11).** Виявлено й виправлено реальну
    проблему: sneak не впливав на зорове виявлення через переплутану `TargetingConditions`. Повністю
    перероблено на шумову модель (sneak/хода/біг/падіння/ламання блоків/дзвін-ріжок) — усі пороги
    підтверджено користувачем.
  - ~~Dust Pillar + camera shake~~ — **готово.** Підтверджено користувачем: відбувається, коли
    сплячий Howler падає зі стелі на землю (`HowlerEntity.createShockwave()`). Окремо від FOV-зуму
    при stun, який уже підтверджено раніше.
  - ~~Смітинг-апгрейд Rolling Chestplate~~ (`rolling_chestplate_smithing.json`,
    `smithing_transform`) — **готово.** Підтверджено користувачем: золоті обладунки + Sturdy
    Shell + шаблон на смітинг-столі дають робочий Rolling Chestplate.
  - ~~Досягнення~~ (`SilencingBlendTrigger`/`ItemUsedOnSilencedLocationTrigger`/`StunningSpeechTrigger`)
    — **готово.** Були зламані через п.12 (directory + icon format) — знайдено й виправлено,
    підтверджено користувачем, що видаються.
  - ~~Збереження кастомних даних~~ (`CrypticSavedData` — список заглушених блоків; capability
    Rolling Chestplate) між повними перезапусками клієнта — **готово.** Підтверджено користувачем:
    переживає повний перезапуск клієнта, не тільки `/reload`.
- **2 deprecation warning** (`initializeClient(Consumer<IClientItemExtensions>)` в
  `RollingChestplateItem`/`ScreamerBlockItem`) — не блокують збірку, `@Deprecated(forRemoval=true)`,
  можна відкласти або пофіксити принагідно, не терміново.

## Як продовжити після `/clear`

Скажи Claude: **"Читай PORT_STATUS.md і продовжуй порт"** — цей файл містить повний контекст.

**Усе функціональне тестування зі списку вище пройдено й підтверджено користувачем.** Лишається
тільки одна дрібниця, не через блокер, а тому що користувач сам вирішив відкласти:
- **curse.maven-залежності** (Farmer's Delight, Gallery, Blueprint, Supplementaries, Selene) —
  дослідницька задача (перевірити наявність NeoForge 1.21.1 білдів), не потребує гри. Мод уже
  компілюється й повністю працює без них (див. розділ "Залишилось зробити" вище) — можна закрити
  пункт зовсім, якщо ніхто не планує повертати цю інтеграцію.

Порт можна вважати завершеним: компіляція чиста, гра стартує без крашів, усі кастомні механіки
(рецепти/лут/теги/зачарування/Bumpy/Screamer/Howler зі стелс-редизайном/звуки/партикли) перевірені
руками в грі й підтверджені користувачем.

Загальний метод роботи в цій сесії, який добре спрацював: якщо щось в грі поводиться дивно — не
здогадуватись, а **звіряти напряму з байткодом/декомпільованим джерелом vanilla/NeoForge** (див.
розділ "Дуже корисний інструмент" вище) і перевіряти через `git diff HEAD -- <file>`, чи це
регресія порту, чи вже існувало в оригіналі 1.20.1, перед тим як виправляти.
