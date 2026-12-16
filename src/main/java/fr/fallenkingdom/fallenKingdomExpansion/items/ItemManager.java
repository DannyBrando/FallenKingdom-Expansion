package fr.fallenkingdom.fallenKingdomExpansion.items;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Recipe;

import java.util.HashMap;
import java.util.Map;

public class ItemManager {
    private final Map<String, Item> registeredItems = new HashMap<>();

    public void registerItem(Item item){
        registeredItems.put(item.getId(), item);
        Recipe recipe = item.getRecipe();
        if (recipe != null){
            Bukkit.addRecipe(recipe);
        }
    }

    public Item getItem(String id){
        return registeredItems.get(id);
    }

}
