package fr.factionbedrock.dontfollowthemap.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

import java.util.ArrayList;
import java.util.List;

/** Writes waxed (non editable) sign text, both in the world and during world generation. */
public class SignWriter
{
    public static void write(SignBlockEntity sign, List<Component> lines, boolean glowing)
    {
        List<Component> messages = new ArrayList<>(lines);
        while (messages.size() < 4) {messages.add(Component.empty());}
        Component[] array = messages.toArray(Component[]::new);
        SignText text = new SignText(array, array, DyeColor.BLACK, glowing);
        if (sign.getLevel() != null)
        {
            sign.setText(text, true);
            sign.setWaxed(true);
        }
        else
        {
            //block entities of chunks being generated have no level yet, and setText would try to notify it
            CompoundTag tag = new CompoundTag();
            tag.put("front_text", SignText.DIRECT_CODEC.encodeStart(NbtOps.INSTANCE, text).result().orElseThrow());
            tag.putBoolean("is_waxed", true);
            sign.load(tag);
        }
    }

    /** Centers the given lines vertically on the sign. */
    public static List<Component> centered(List<Component> lines)
    {
        List<Component> result = new ArrayList<>();
        if (lines.size() <= 2) {result.add(Component.empty());}
        result.addAll(lines);
        return result;
    }
}
