package fr.fallenkingdom.fallenKingdomExpansion.items;

import fr.fallenkingdom.fallenKingdomExpansion.FK;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class EnderBag extends Item {
    private final FK plugin;
    private final NamespacedKey key;

    public EnderBag(){
        super("ender_bag");
        this.plugin = FK.plugin;
        this.key = new NamespacedKey(plugin, "item_id");
    }

    @Override
    public ItemStack buildItem() {
        ItemStack item = ItemStack.of(Material.MUSIC_DISC_11);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "ender_bag");
        meta.setItemModel(new NamespacedKey("survival", "weapons/ender_bag"));
        meta.itemName(Component.translatable("item.survival.ender_bag", "Ender Bag"));
        meta.setRarity(ItemRarity.EPIC);
        item.setItemMeta(meta);
        item.unsetData(DataComponentTypes.JUKEBOX_PLAYABLE);

        return item;
    }

    @Override
    public void onUse(Player player) {
        player.openInventory(player.getEnderChest());
        player.playSound(player, Sound.BLOCK_ENDER_CHEST_OPEN, 1f, 1f);
        player.playSound(player, Sound.ITEM_BUNDLE_INSERT, 1f, 1F);
    }

    @Override
    public ShapedRecipe getRecipe(){
        NamespacedKey recipeKey = new NamespacedKey(plugin, "ender_bag");
        ShapedRecipe recipe = new ShapedRecipe(recipeKey, this.buildItem());

        recipe.shape("SSS", "AEA", "AAA");
        recipe.setIngredient('S', Material.ENDER_EYE);
        recipe.setIngredient('E', Material.ENDER_CHEST);
        recipe.setIngredient('A', Material.OBSIDIAN);

        return recipe;
    }

}
