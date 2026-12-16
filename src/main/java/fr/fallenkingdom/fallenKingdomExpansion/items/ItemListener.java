package fr.fallenkingdom.fallenKingdomExpansion.items;

import fr.fallenkingdom.fallenKingdomExpansion.FK;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.Powerable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class ItemListener implements Listener {

    private final ItemManager itemManager;
    private final NamespacedKey key;
    private final FK plugin = FK.plugin;

    public ItemListener(ItemManager itemManager, FK plugin){
        this.itemManager = itemManager;
        this.key = new NamespacedKey(plugin, "item_id");
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event){
        if (!event.getAction().isRightClick()) return;
        if (event.getClickedBlock() != null && !event.getPlayer().isSneaking()) {
            Block block = event.getClickedBlock();
            if (block.getState() instanceof InventoryHolder) return;
            BlockData data = block.getBlockData();
            if (data instanceof Powerable || data instanceof Openable) return;
            if (isWorkstation(block.getType())) return;
        }

        ItemStack itemStack = event.getItem();
        if (itemStack == null || !itemStack.hasItemMeta()) return;

        String itemId = event.getItem().getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);

        if (itemId != null){
            Item item = itemManager.getItem(itemId);
            if (item != null){
                item.onUse(event.getPlayer());
                event.setCancelled(true);
            }
        }

    }

    private boolean isWorkstation(Material material) {
        return switch (material) {
            case CRAFTING_TABLE, ANVIL, CHIPPED_ANVIL, DAMAGED_ANVIL,
                 ENCHANTING_TABLE, GRINDSTONE, LOOM, CARTOGRAPHY_TABLE,
                 SMITHING_TABLE, STONECUTTER, BEACON, CHISELED_BOOKSHELF,
                 LECTERN, BELL, ENDER_CHEST -> true;
            default -> false;
        };
    }

    @EventHandler
    public void inventoryChanged(EntityPickupItemEvent event){
        if (!(event.getEntity() instanceof Player p)) return;

        ItemStack item = event.getItem().getItemStack();
        if (item.getType() == Material.ENDER_EYE){
            p.discoverRecipe(new NamespacedKey(plugin, "ender_bag"));
        }

    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event){
        if (event.getWhoClicked() instanceof Player p){
            ItemStack item = event.getCurrentItem();
            if (item == null) return;
            if (item.getType() == Material.ENDER_EYE){
                p.discoverRecipe(new NamespacedKey(plugin, "ender_bag"));
            }
        }
    }

}
