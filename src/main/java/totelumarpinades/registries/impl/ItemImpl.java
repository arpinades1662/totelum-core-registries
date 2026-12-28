package totelumarpinades.registries.impl;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import totelumarpinades.registries.api.ItemRef;

//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
//? if >=1.20.5 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
*///?}

/** Custom data is an NBT tag up to 1.20.4 and a component from 1.20.5. */
public final class ItemImpl implements ItemRef {
    private final ItemStack stack;

    public ItemImpl(ItemStack stack) {
        this.stack = stack;
    }

    static ItemRef create(String id, int count) {
        //? if >=1.21.2 {
        /*Item item = BuiltInRegistries.ITEM.getValue(Ids.of(id));
        *///?} elif >=1.19.3 {
        Item item = BuiltInRegistries.ITEM.get(Ids.of(id));
        //?} else {
        /*Item item = Registry.ITEM.get(Ids.of(id));
        *///?}
        return new ItemImpl(new ItemStack(item, count));
    }

    static String idOf(ItemStack stack) {
        if (stack.isEmpty()) return "minecraft:air";
        //? if >=1.19.3 {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        //?} else {
        /*return Registry.ITEM.getKey(stack.getItem()).toString();
        *///?}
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
        //? if >=1.21.5 {
        /*CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getStringOr(key, "");
        *///?} elif >=1.20.5 {
        /*CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getString(key);
        *///?} else {
        return stack.getTag() == null ? "" : stack.getTag().getString(key);
        //?}
    }

    @Override
    public void setData(String key, String value) {
        //? if >=1.20.5 {
        /*CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (value.isEmpty()) tag.remove(key);
            else tag.putString(key, value);
        });
        *///?} else {
        if (!value.isEmpty()) stack.getOrCreateTag().putString(key, value);
        else stack.removeTagKey(key);
        //?}
    }

    @Override
    public void enchant(totelumarpinades.registries.api.WorldRef world, int level) {
        if (world.raw() instanceof net.minecraft.server.level.ServerLevel) Fighting.enchant(stack, (net.minecraft.server.level.ServerLevel) world.raw(), level);
    }

    @Override
    public boolean isIn(String tag) {
        return Fighting.itemIn(stack, tag);
    }

    @Override
    public Object raw() {
        return stack;
    }
}