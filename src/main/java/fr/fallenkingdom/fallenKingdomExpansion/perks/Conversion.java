package fr.fallenkingdom.fallenKingdomExpansion.perks;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;


public class Conversion extends Perk {

    public Conversion(PerkType type, String id) {
        super(type, id);
    }

    @Override
    public void onAttack(Player p, LivingEntity victim, Event e){
        if (!(e instanceof EntityDamageByEntityEvent event)) return;

        double power = event.getDamage() / 3;

        double x = p.getLocation().getX() - victim.getLocation().getX();
        double z = p.getLocation().getZ() - victim.getLocation().getZ();

        victim.knockback(power, x, z);
        event.setCancelled(true);
    }

}
