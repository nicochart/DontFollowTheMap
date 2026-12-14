package fr.factionbedrock.dontfollowthemap.registry;

import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

public class DFTMItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DontFollowTheMap.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DontFollowTheMap.MODID);

    public static final RegistryObject<Item> SEAL = register("seal", props -> new BlockItem(DFTMBlocks.SEAL.get(), props.rarity(Rarity.EPIC)));
    //its lore is in the tooltip: 1.20.1 items have no default lore
    public static final RegistryObject<Item> SEAL_FRAGMENT = register("seal_fragment", props -> new Item(props.rarity(Rarity.EPIC).fireResistant().stacksTo(16))
    {
        @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {tooltip.add(Component.translatable("item.dontfollowthemap.seal_fragment.lore").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));}
    });
    //1.20.1 tints spawn eggs with two colors: white leaves Herobrine's texture as it is, the possessed animals' are those of the plain ones
    //(Forge's eggs: the entities are registered after the items)
    public static final RegistryObject<Item> HEROBRINE_SPAWN_EGG = register("herobrine_spawn_egg", props -> new ForgeSpawnEggItem(DFTMEntities.HEROBRINE, 0xFFFFFF, 0xFFFFFF, props.rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> POSSESSED_SHEEP_SPAWN_EGG = register("possessed_sheep_spawn_egg", props -> new ForgeSpawnEggItem(DFTMEntities.POSSESSED_SHEEP, 0xE7E7E7, 0xFFB5B5, props));
    public static final RegistryObject<Item> POSSESSED_COW_SPAWN_EGG = register("possessed_cow_spawn_egg", props -> new ForgeSpawnEggItem(DFTMEntities.POSSESSED_COW, 0x443626, 0xA1A1A1, props));
    public static final RegistryObject<Item> POSSESSED_PIG_SPAWN_EGG = register("possessed_pig_spawn_egg", props -> new ForgeSpawnEggItem(DFTMEntities.POSSESSED_PIG, 0xF0A5A2, 0xDB635F, props));
    public static final RegistryObject<Item> POSSESSED_CHICKEN_SPAWN_EGG = register("possessed_chicken_spawn_egg", props -> new ForgeSpawnEggItem(DFTMEntities.POSSESSED_CHICKEN, 0xA1A1A1, 0xFF0000, props));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dontfollowthemap"))
            .icon(() -> SEAL_FRAGMENT.get().getDefaultInstance())
            .displayItems((parameters, output) ->
            {
                output.accept(SEAL.get());
                output.accept(SEAL_FRAGMENT.get());
                output.accept(HEROBRINE_SPAWN_EGG.get());
                output.accept(POSSESSED_SHEEP_SPAWN_EGG.get());
                output.accept(POSSESSED_COW_SPAWN_EGG.get());
                output.accept(POSSESSED_PIG_SPAWN_EGG.get());
                output.accept(POSSESSED_CHICKEN_SPAWN_EGG.get());
            })
            .build());

    private static RegistryObject<Item> register(String name, Function<Item.Properties, Item> factory) {return ITEMS.register(name, () -> factory.apply(new Item.Properties()));}
}
