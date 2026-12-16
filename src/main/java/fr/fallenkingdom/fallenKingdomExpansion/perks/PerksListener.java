package fr.fallenkingdom.fallenKingdomExpansion.perks;

import fr.fallenkingdom.fallenKingdomExpansion.FK;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class PerksListener implements Listener {
    final FK plugin = FK.plugin;
    final NamespacedKey key = new NamespacedKey("minecraft", "has_perks");
    final NamespacedKey perkKey = new NamespacedKey("minecraft", "perk");

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent e) {
        if (e.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) return;
        if (!(e.getDamager() instanceof Player player) || !(e.getEntity() instanceof LivingEntity victim)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        perkItem(meta, player, victim, e);

    }

    public void perkItem(ItemMeta meta, Player player, LivingEntity victim, Event e) {
        PersistentDataContainer data = meta.getPersistentDataContainer();

        if (data.has(perkKey, PersistentDataType.STRING)) {
            String id = data.get(perkKey, PersistentDataType.STRING);
            if (id == null) return;

            Perk perk = PerksManager.getPerk(id);
            if (perk == null || perk.getType() != PerkType.POST_ATTACK) return;

            perk.onAttack(player, victim, e);
        }
    }

}
