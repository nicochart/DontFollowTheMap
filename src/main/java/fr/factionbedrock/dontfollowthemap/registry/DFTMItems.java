package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;

public class DFTMItems
{
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DontFollowTheMap.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DontFollowTheMap.MODID);

    public static final DeferredItem<Item> SEAL = register("seal", props -> new BlockItem(DFTMBlocks.SEAL.get(), props.useBlockDescriptionPrefix().rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> SEAL_FRAGMENT = register("seal_fragment", props -> new Item(props.rarity(Rarity.EPIC).fireResistant().stacksTo(16)
            .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.dontfollowthemap.seal_fragment.lore"))))));
    public static final DeferredItem<Item> HEROBRINE_SPAWN_EGG = register("herobrine_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(DFTMEntities.HEROBRINE.get()).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> POSSESSED_SHEEP_SPAWN_EGG = register("possessed_sheep_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(DFTMEntities.POSSESSED_SHEEP.get())));
    public static final DeferredItem<Item> POSSESSED_COW_SPAWN_EGG = register("possessed_cow_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(DFTMEntities.POSSESSED_COW.get())));
    public static final DeferredItem<Item> POSSESSED_PIG_SPAWN_EGG = register("possessed_pig_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(DFTMEntities.POSSESSED_PIG.get())));
    public static final DeferredItem<Item> POSSESSED_CHICKEN_SPAWN_EGG = register("possessed_chicken_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(DFTMEntities.POSSESSED_CHICKEN.get())));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dontfollowthemap"))
            .icon(SEAL_FRAGMENT::toStack)
            .displayItems((parameters, output) ->
            {
                output.accept(SEAL);
                output.accept(SEAL_FRAGMENT);
                output.accept(HEROBRINE_SPAWN_EGG);
                output.accept(POSSESSED_SHEEP_SPAWN_EGG);
                output.accept(POSSESSED_COW_SPAWN_EGG);
                output.accept(POSSESSED_PIG_SPAWN_EGG);
                output.accept(POSSESSED_CHICKEN_SPAWN_EGG);
            })
            .build());

    private static DeferredItem<Item> register(String name, Function<Item.Properties, Item> factory) {return ITEMS.registerItem(name, factory);}
}
