package fr.fallenkingdom.fallenKingdomExpansion.perks;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public abstract class Perk {
    PerkType type;
    String id;

    public Perk(PerkType type, String id) {
        this.type = type;
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public PerkType getType() {
        return type;
    }

    public void onAttack(Player player, LivingEntity entity, Event event){}

}
