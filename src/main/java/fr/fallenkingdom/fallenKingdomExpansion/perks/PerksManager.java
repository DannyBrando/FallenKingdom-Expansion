package fr.fallenkingdom.fallenKingdomExpansion.perks;

import java.util.HashMap;
import java.util.Map;

public class PerksManager {
    public static PerksManager instance;

    static final Map<String, Perk> perks = new HashMap<>();

    public PerksManager(){
        instance = this;
        register(new TargetLock(PerkType.POST_ATTACK, "target_lock"));
        register(new Conversion(PerkType.POST_ATTACK, "conversion"));
    }

    public void register(Perk perk){
        perks.put(perk.getId(), perk);
    }

    public static Perk getPerk(String id){
        return perks.get(id);
    }

}
