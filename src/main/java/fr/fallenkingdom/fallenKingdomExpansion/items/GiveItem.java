package fr.fallenkingdom.fallenKingdomExpansion.items;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

public class GiveItem implements CommandExecutor {
    private final ItemManager itemManager;

    public GiveItem(ItemManager itemManager) {
        this.itemManager = itemManager;
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (!(sender instanceof Player player)) return true;
        if (args.length == 0) return false;

        String id = args[0];
        Item customItem = itemManager.getItem(id);

        if (customItem != null) {
            player.getInventory().addItem(customItem.buildItem());
            player.sendMessage("§aTu as reçu l'item : " + id);
        } else {
            player.sendMessage("§cItem inconnu !");
        }

        return true;
    }
}
