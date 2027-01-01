package cliffordha.totvw.datagen;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.registry.VWBlocks;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.tag.VWItemTags;
import cliffordha.totvw.worldgen.dimension.VWDimensions;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static net.minecraft.advancements.triggers.InventoryChangeTrigger.TriggerInstance.hasItems;

public class VWAdvancements extends FabricAdvancementProvider {
    public VWAdvancements(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    public static final String TALES_OF_THE_VERDANT_WIND = TOTVW.MOD_NAME_LONG;
    public static final String WEIGHTLESS_MINERALS = "Weightless Minerals";
    public static final String A_PATH_TOWARDS_TOMORROW = "A Path Towards Tomorrow";
    public static final String LIGHT_AS_THE_WIND = "Light As The Wind";
    public static final String CONDENSED_WIND = "Condensed Wind";
    public static final String A_WOLF_ACCOMPANIED_BY_THE_WINDS = "A Wolf Accompanied By The Winds";
    public static final String A_LIGHT_COMPANION = "A Light Companion";
    public static final String TASTES_LIKE_INK = "Tastes Like Ink";

    public static final String A_WORLD_LOST_IN_TIME = "A World Lost In Time";
    public static final String POWER_BEYOND_REASON = "Power Beyond Reason";
    public static final String BOUND_BY_A_THREAD = "Bound By A Thread";
    public static final String HOLDER_OF_LIFE = "Holder of Life";
    public static final String DEATHLY_DEFIANCE = "Deathly Defiance";
    public static final String THE_PRECURSORS_LEGACY = "The Precursor's Legacy";

    // RUNESTONE RELATED
    public static final String SPIRITUAL_VANGUARD = "Spiritual Vanguard";
    public static final String POSTMORTAL_ACCESS_DENIED = "Postmortal Access Denied";
    public static final String TRANSCENDENT_WAYFARER = "Transcendent Wayfarer";
    public static final String A_BUNDLE_OF_WOLVES = "A Bundle of Wolves!";

    // ENCHANTMENTS RELATED
    public static final String FRAGMENTED_ENCHANTMENTS = "Fragmented Enchantments";
    public static final String VOLATILE_NECROMANCY = "Volatile Necromancy";
    public static final String CHARRED_TO_THE_MAX = "Charred to the Max";

    @Override
    public void generateAdvancement(HolderLookup.Provider provider, Consumer<AdvancementHolder> consumer) {
        var items = provider.lookupOrThrow(Registries.ITEM);

        AdvancementHolder root = createAdvancementHolder(
                new BaseInfo(TALES_OF_THE_VERDANT_WIND, "Explore the verdant place\nwith your companions"),
                new DisplayInfo(null, VWItems.VERIXIUM_PICKAXE, TOTVW.registerID("block/verdant_moss_block"), VWColors.VERDANT_WIND),
                new Info(AdvancementType.TASK, true, true, false),
                null,
                consumer
        );

        AdvancementHolder weightlessMinerals = createAdvancementHolder(
                new BaseInfo(WEIGHTLESS_MINERALS, "Obtain a Verixium Chunk"),
                new DisplayInfo(root, VWItems.VERIXIUM_CHUNK, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.TASK, true, false, false),
                () -> hasItems(itemPredicate(
                        items,
                        VWItems.VERIXIUM_CHUNK,
                        VWItems.VERIXIUM_SEDIMENT,
                        VWItems.CONDENSED_VERIXIUM,
                        VWItems.VERIXIUM_SHARD,
                        VWItems.VERIXIUM_POWDER)
                ),
                consumer
        );

        AdvancementHolder aPathTowardsTomorrow = createAdvancementHolder(
                new BaseInfo(A_PATH_TOWARDS_TOMORROW, "Find your two peas in a pod"),
                new DisplayInfo(weightlessMinerals, Items.HEART_POTTERY_SHERD, null, -1),
                new Info(AdvancementType.TASK, true, true, false),
                null,
                consumer
        );

        AdvancementHolder lightAsTheWind = createAdvancementHolder(
                new BaseInfo(LIGHT_AS_THE_WIND, "Obtain a full set of Verixium armor"),
                new DisplayInfo(weightlessMinerals, VWItems.VERIXIUM_CHESTPLATE, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> hasItems(VWItems.VERIXIUM_HELMET, VWItems.VERIXIUM_CHESTPLATE, VWItems.VERIXIUM_LEGGINGS, VWItems.VERIXIUM_BOOTS),
                consumer
        );

        AdvancementHolder condensedWind = createAdvancementHolder(
                new BaseInfo(CONDENSED_WIND, "Obtain a Verixium Armor Upgrade Template"),
                new DisplayInfo(weightlessMinerals, VWItems.VERIXIUM_ARMOR_UPGRADE_TEMPLATE, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> hasItems(VWItems.VERIXIUM_ARMOR_UPGRADE_TEMPLATE),
                consumer
        );

        AdvancementHolder aWolfAccompaniedByTheWinds = createAdvancementHolder(
                new BaseInfo(A_WOLF_ACCOMPANIED_BY_THE_WINDS, "Give your companion a lightweight armor"),
                new DisplayInfo(condensedWind, VWItems.VERIXIUM_WOLF_ARMOR, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> useItemOnWolf(provider, VWItems.VERIXIUM_WOLF_ARMOR),
                consumer
        );

        AdvancementHolder tastesLikeInk = createAdvancementHolder(
                new BaseInfo(TASTES_LIKE_INK, "Obtain a bucket of Verixium Fluid"),
                new DisplayInfo(root, VWItems.VERIXIUM_FLUID_BUCKET, null, -1),
                new Info(AdvancementType.TASK, true, true, false),
                () -> hasItems(VWItems.VERIXIUM_FLUID_BUCKET),
                consumer
        );

        AdvancementHolder aWorldLostInTime = createAdvancementHolder(
                new BaseInfo(A_WORLD_LOST_IN_TIME, "Discover the hidden Fragmented World"),
                new DisplayInfo(root, VWBlocks.VERDANT_SPRUCE_SAPLING, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> PlayerTrigger.TriggerInstance.located(new LocationPredicate.Builder().setDimension(VWDimensions.NOLAYAN)),
                consumer
        );

        AdvancementHolder thePrecursorsLegacy = createAdvancementHolder(
                new BaseInfo(THE_PRECURSORS_LEGACY, "Obtain all the manifestations of the Fragmented World's influence"),
                new DisplayInfo(aWorldLostInTime, VWItems.Pages.OLD_SCATTERED_PAGE, null, VWColors.DEFAULT),
                new Info(AdvancementType.CHALLENGE, true, true, true),
                () -> hasItems(
                        VWItems.GENESIS_RUNESTONE_PLATE,
                        VWItems.SOUL_RUNESTONE_PLATE,
                        VWItems.TETHER_RUNESTONE_PLATE,
                        VWItems.EFFLORESCENCE_RUNESTONE_PLATE,
                        VWItems.HAVOC_RUNESTONE_PLATE
                ),
                consumer
        );

        AdvancementHolder powerBeyondReason = createAdvancementHolder(
                new BaseInfo(POWER_BEYOND_REASON, "Obtain a runestone artifact"),
                new DisplayInfo(root, VWItems.ENCHAINED_PRIMORDIAL_RUNESTONE_PLATE, null, -1),
                new Info(AdvancementType.TASK, true, true, false),
                () -> hasItems(itemPredicate(items, VWItemTags.RUNESTONE_PLATES)),
                consumer
        );

        AdvancementHolder boundByAThread = createAdvancementHolder(
                new BaseInfo(BOUND_BY_A_THREAD, "Find a way for your wolf companion to attack multiple entities at once"),
                new DisplayInfo(powerBeyondReason, VWItems.TETHER_RUNESTONE_PLATE, null, VWColors.RUNESTONE_TETHER),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> useItemOnWolf(provider, VWItems.TETHER_RUNESTONE_PLATE),
                consumer
        );

        AdvancementHolder holderOfLife = createAdvancementHolder(
                new BaseInfo(HOLDER_OF_LIFE, "Find a way to make your companion's step bloom with life"),
                new DisplayInfo(powerBeyondReason, VWItems.EFFLORESCENCE_RUNESTONE_PLATE, null, VWColors.RUNESTONE_EFFLORESCENCE),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> useItemOnWolf(provider, VWItems.EFFLORESCENCE_RUNESTONE_PLATE),
                consumer
        );

        AdvancementHolder deathlyDefiance = createAdvancementHolder(
                new BaseInfo(DEATHLY_DEFIANCE, "Find a way to gain the Havoc status effect"),
                new DisplayInfo(powerBeyondReason, VWItems.HAVOC_RUNESTONE_PLATE, null, VWColors.HAVOC_PARTICLE),
                new Info(AdvancementType.CHALLENGE, true, true, false),
                () -> useItemOnWolf(provider, VWItems.HAVOC_RUNESTONE_PLATE),
                consumer
        );

        AdvancementHolder aLightCompanion = createAdvancementHolder(
                new BaseInfo(A_LIGHT_COMPANION, "Carry your wolf companion's soul with you"),
                new DisplayInfo(powerBeyondReason, VWItems.SOUL_RUNESTONE_PLATE, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder aBundleOfWolves = createAdvancementHolder(
                new BaseInfo(A_BUNDLE_OF_WOLVES, "Carry more than 4 souls of your wolf companions"),
                new DisplayInfo(aLightCompanion, Items.BUNDLE, null, VWColors.VERDANT_WIND),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder spiritualVanguard = createAdvancementHolder(
                new BaseInfo(SPIRITUAL_VANGUARD, "Take your wolf companion to countless battles while using the Tether Runestone"),
                new DisplayInfo(boundByAThread, Items.SHIELD, null, VWColors.RUNESTONE_TETHER),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );
        AdvancementHolder transcendentWayfarer = createAdvancementHolder(
                new BaseInfo(TRANSCENDENT_WAYFARER, "Use the power of the Tether Runestone to transport your wolf companion to the Fragmented World or vice versa"),
                new DisplayInfo(boundByAThread, Items.POWERED_RAIL, null, VWColors.RUNESTONE_TETHER),
                new Info(AdvancementType.TASK, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder fragmentedEnchantments = createAdvancementHolder(
                new BaseInfo(FRAGMENTED_ENCHANTMENTS, "Enchant your gears with any of the new Enchantments granted by the Fragmented World"),
                new DisplayInfo(root, Items.ENCHANTED_BOOK, null, -1),
                new Info(AdvancementType.TASK, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder volatileNecromancy = createAdvancementHolder(
                new BaseInfo(VOLATILE_NECROMANCY, "Let your wolf companion summon more than 100 Witherwolves"),
                new DisplayInfo(fragmentedEnchantments, Items.WITHER_ROSE, null, VWColors.WITHERING),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder charredToTheMax = createAdvancementHolder(
                new BaseInfo(CHARRED_TO_THE_MAX, "Let your wolf companion incinerate the soul out of its target while utilizing the Ignition enchantment in the Nether. Ignition-related reactions that must be equal to or more than 30 damage points"),
                new DisplayInfo(fragmentedEnchantments, Items.SMOKER, null, VWColors.IGNITION),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );

        AdvancementHolder postmortalAccessDenied = createAdvancementHolder(
                new BaseInfo(POSTMORTAL_ACCESS_DENIED, "Deny your target's ability to use Totem of Undying while in the Expulsion state of the Havoc effect"),
                new DisplayInfo(deathlyDefiance, Items.SKELETON_SKULL, null, VWColors.RUNESTONE_HAVOC),
                new Info(AdvancementType.CHALLENGE, true, true ,false),
                null,
                consumer
        );
    }

    record BaseInfo(String name, String description) {}
    record DisplayInfo(AdvancementHolder parent, ItemLike icon, Identifier bg, int color) {}
    record Info(AdvancementType type, boolean showToast, boolean announceToChat, boolean hidden) {}

    private static AdvancementHolder createAdvancementHolder(BaseInfo detailForm, DisplayInfo displayForm, Info form, Supplier<Criterion<?>> criterion, Consumer<AdvancementHolder> consumer) {
        Component name = displayForm.color() == -1 ? title(detailForm.name()) : title(detailForm.name(), displayForm.color());
        Advancement.Builder builder = Advancement.Builder.advancement();
        if (displayForm.parent() != null) {
            builder.parent(displayForm.parent());
        }
        if (displayForm.bg() != null) {
            builder.rootDisplay(
                    displayForm.icon().asItem(),
                    name, description(detailForm.description()),
                    displayForm.bg(),
                    form.type(), form.showToast(), form.announceToChat(), form.hidden());
        } else {
            builder.display(
                    displayForm.icon().asItem(),
                    name, description(detailForm.description()),
                    form.type(), form.showToast(), form.announceToChat(), form.hidden()
            );
        }
        if (criterion == null) {
            builder.addCriterion("", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
        } else {
            builder.addCriterion(sanitizeID(detailForm.name()), criterion.get());
        }
        return builder.save(consumer, getConstructedID(detailForm.name()));
    }

    public static Identifier getConstructedID(String value) {
        return getIdentifier(sanitizeID(value));
    }
    private static String sanitizeID(String value) {
        String id = value.toLowerCase().replace(" ", "_");
        for (char c : id.toCharArray()) {
            if (!Character.isLetter(c) && c != '_') {
                id = id.replace(c, ' ');
            }
        }
        return id.replace(" ", "");
    }

    private static Criterion<PlayerInteractTrigger.TriggerInstance> useItemOnWolf(HolderLookup.Provider registry, Item item) {
        return useItemOn(registry, EntityTypes.WOLF, item);
    }
    private static Criterion<PlayerInteractTrigger.TriggerInstance> useItemOn(HolderLookup.Provider registry, EntityType<?> entityType, Item item) {
        return PlayerInteractTrigger.TriggerInstance.itemUsedOnEntity(
                itemPredicate(registry.lookupOrThrow(Registries.ITEM), item),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(registry.lookupOrThrow(Registries.ENTITY_TYPE), entityType)))
        );
    }
    static Optional<Holder<LootItemCondition>> getWolfCriteria(HolderLookup<EntityType<?>> registry) {
        return Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().of(registry, EntityTypes.WOLF)));
    }

    static Criterion<InventoryChangeTrigger.TriggerInstance> hasItemsCriteria(HolderLookup.RegistryLookup<Item> registry, Item... items) {
        return hasItems(items);
    }
    
    private static ItemPredicate.Builder itemPredicate(HolderLookup.RegistryLookup<Item> registry, Item item) {
        return ItemPredicate.Builder.item().of(registry, item);
    }
    private static ItemPredicate.Builder itemPredicate(HolderLookup.RegistryLookup<Item> registry, Block block) {
        return ItemPredicate.Builder.item().of(registry, block);
    }
    private static ItemPredicate.Builder itemPredicate(HolderLookup.RegistryLookup<Item> registry, TagKey<Item> tag) {
        return ItemPredicate.Builder.item().of(registry, tag);
    }
    private static ItemPredicate.Builder itemPredicate(HolderLookup.RegistryLookup<Item> registry, ItemLike... items) {
        return ItemPredicate.Builder.item().of(registry, items);
    }

    private static Component title(String text) {
        return Component.literal(text);
    }
    private static Component title(String text, int color) {
        return Component.literal(text).withColor(color);
    }
    private static Component description(String text) {
        return Component.literal(text).withColor(VWColors.VERDANT_WIND_MUTED);
    }
    private static Identifier getIdentifier(String id) {
        return TOTVW.registerID("story/" + id);
    }
}