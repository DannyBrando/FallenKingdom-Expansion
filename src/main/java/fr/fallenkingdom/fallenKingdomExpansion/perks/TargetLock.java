package fr.fallenkingdom.fallenKingdomExpansion.perks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.CommandStorage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TargetLock extends Perk {
    final Scoreboard main =  Bukkit.getScoreboardManager().getMainScoreboard();
    final Objective playerID = main.getObjective("global.ID");

    Map<UUID, TargetData> targetData = new HashMap<>();

    private static class TargetData {
        public UUID player;
        public LivingEntity target;
        public int stacks = 0;
        public long time;

        public TargetData(UUID player, LivingEntity target) {
            this.player = player;
            this.target = target;
            this.time = System.currentTimeMillis() + 5000;
        }

        public void refresh(){
            this.time = System.currentTimeMillis() + 5000;
        }

        public void reset(){
            this.time = System.currentTimeMillis() + 5000;
            this.stacks = 0;
        }

        public void addStack(){
            if (stacks < 10) stacks++;
        }

    }

    public TargetLock(PerkType type, String id) {
        super(type, id);
    }

    @Override
    public void onAttack(Player p, LivingEntity victim, Event e) {
        if (!(e instanceof EntityDamageByEntityEvent event)) return;

        UUID uuid = p.getUniqueId();

        if (targetData.get(uuid) != null && targetData.get(uuid).target != victim) {
            targetData.remove(uuid);
        }

        TargetData data = targetData.computeIfAbsent(uuid, u -> new TargetData(u, victim));
        if (data.time < System.currentTimeMillis()) data.reset();

        // Not powerful enough
        if (event.getDamage() < 4) return;

        // Bonus Damage Calc
        event.setDamage(event.getDamage() + 0.6 * data.stacks);
        //event.setDamage(event.getDamage() + (event.getDamage() * (0.075 * data.stacks)));

        data.refresh();
        data.addStack();

        // Get Scoreboard
        final Objective timer = main.getObjective("target_lock.timer");
        final Objective stacks = main.getObjective("target_lock.stacks");

        // Set Scoreboard
        if (timer == null || stacks == null) return;

        timer.getScore(p.getName()).setScore(100);
        stacks.getScore(p.getName()).setScore(data.stacks);

    }

    private CompoundTag getPlayerDataStorage(){
        MinecraftServer nms = MinecraftServer.getServer();
        CommandStorage commandStorage = nms.getCommandStorage();
        NamespacedKey key = new NamespacedKey("minecraft", "player_data");

        var uniqueID = io.papermc.paper.adventure.PaperAdventure.asVanilla(key);
        return commandStorage.get(uniqueID);
    }

    private @Nullable String getActionbarJson(Player p, CompoundTag storageData){
        if (storageData == null) return null;

        if (playerID == null) return null;
        int id = playerID.getScore(p.getName()).getScore();

        if (!storageData.contains("players")) return null;
        CompoundTag players = storageData.getCompoundOrEmpty("players");

        if (!players.contains(String.valueOf(id))) return null;
        CompoundTag playerFolder = players.getCompoundOrEmpty(String.valueOf(id));

        if (!playerFolder.contains("actionbar")) return null;
        return playerFolder.getStringOr("actionbar", "null");
    }

}
