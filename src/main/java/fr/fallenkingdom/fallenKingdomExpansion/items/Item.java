package fr.fallenkingdom.fallenKingdomExpansion.items;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

public abstract class Item{
    private final String id;

    public Item(String id){
        this.id = id;
    }

    public String getId(){
        return id;
    }

    public Recipe getRecipe(){
        return null;
    }

    public abstract ItemStack buildItem();

    public abstract void onUse(Player player);
}
