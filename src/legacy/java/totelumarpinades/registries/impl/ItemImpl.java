package totelumarpinades.registries.impl;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.World;
import totelumarpinades.registries.api.ItemRef;
import totelumarpinades.registries.api.WorldRef;
import totelumarpinades.registries.api.WorldRef;

public final class ItemImpl implements ItemRef {
    private final ItemStack stack;

    public ItemImpl(ItemStack stack) {
        this.stack = stack;
    }

    static ItemRef create(String id, int count) {
        return new ItemImpl(OldNames.stack(id, count));
    }

    static String idOf(ItemStack stack) {
        return stack.isEmpty() ? "minecraft:air" : OldNames.of(stack);
    }

    @Override
    public String id() {
        return idOf(stack);
    }

    @Override
    public int count() {
        return stack.getCount();
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public void shrink(int amount) {
        stack.shrink(amount);
    }

    @Override
    public String data(String key) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? "" : tag.getString(key);
    }

    @Override
    public void setData(String key, String value) {
        if (!value.isEmpty()) {
            if (stack.getTagCompound() == null) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setString(key, value);
        } else if (stack.getTagCompound() != null) {
            stack.getTagCompound().removeTag(key);
            // With an empty one it would not stack with those that never had any.
            if (stack.getTagCompound().isEmpty()) stack.setTagCompound(null);
        }
    }

    @Override
    public void enchant(WorldRef world, int level) {
        if (!world.isClient()) Fighting.enchant(stack, ((World) world.raw()).rand, level);
    }

    @Override
    public Object raw() {
        return stack;
    }
}