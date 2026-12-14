package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * The cure item: a honey bottle flagged with a persistent data tag so it
 * cannot be faked. Crafted from Diamond + 4 Honey Bottles + 4 Bones.
 */
public final class CureItem {

    private final NamespacedKey tagKey;

    public CureItem(Main plugin) {
        this.tagKey = new NamespacedKey(plugin, "cure");
    }

    public ItemStack create() {
        ItemStack item = new ItemStack(Material.HONEY_BOTTLE, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        meta.displayName(Component.text("Cure").color(NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true));
        meta.lore(java.util.List.of(
                Component.text("Drink to cure the infection.").color(NamedTextColor.GRAY)
        ));
        meta.getPersistentDataContainer().set(tagKey, PersistentDataType.STRING, "true");
        item.setItemMeta(meta);
        return item;
    }

    public boolean isCureItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        String tag = meta.getPersistentDataContainer().get(tagKey, PersistentDataType.STRING);
        return "true".equals(tag);
    }

    /** Registers the shaped recipe: Diamond center, 4 Honey Bottles (edges), 4 Bones (corners). */
    public void registerRecipe(Main plugin) {
        NamespacedKey key = new NamespacedKey(plugin, "cure_recipe");
        ShapedRecipe recipe = new ShapedRecipe(key, create());
        recipe.shape("BHB", "BDB", "BHB");
        recipe.setIngredient('B', Material.BONE);
        recipe.setIngredient('H', Material.HONEY_BOTTLE);
        recipe.setIngredient('D', Material.DIAMOND);
        plugin.getServer().addRecipe(recipe);
    }
}
