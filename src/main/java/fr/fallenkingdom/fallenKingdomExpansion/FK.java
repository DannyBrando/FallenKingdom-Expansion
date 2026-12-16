package fr.fallenkingdom.fallenKingdomExpansion;

import fr.fallenkingdom.fallenKingdomExpansion.commands.Pull;
import fr.fallenkingdom.fallenKingdomExpansion.commands.Report;
import fr.fallenkingdom.fallenKingdomExpansion.commands.ReportTabCompleter;
import fr.fallenkingdom.fallenKingdomExpansion.items.*;
import fr.fallenkingdom.fallenKingdomExpansion.perks.PerksListener;
import fr.fallenkingdom.fallenKingdomExpansion.perks.PerksManager;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Objective;

import java.io.File;
import java.util.Objects;

public final class FK extends JavaPlugin implements Listener {
    public static FK plugin;

    private ItemManager itemManager;
    private BukkitTask task;

    @Override
    public void onEnable() {
        if (!containsDatapack()){
            getLogger().severe("the Required Datapack is missing, plugin stopping.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        plugin = this;

        this.itemManager = new ItemManager();
        registerItems();

        getLogger().info("Plugin loaded !");
        Objects.requireNonNull(getCommand("give_item")).setExecutor(new GiveItem(itemManager));
        Objects.requireNonNull(getCommand("report")).setExecutor(new Report());
        Objects.requireNonNull(getCommand("report")).setTabCompleter(new ReportTabCompleter());
        Objects.requireNonNull(getCommand("pull")).setExecutor(new Pull());

        new PerksManager();

        getServer().getPluginManager().registerEvents(new ItemListener(itemManager, this), this);
        getServer().getPluginManager().registerEvents(new PerksListener(), this);

        Bukkit.getScheduler().runTaskLater(this, this::enablePlugin, 200L);

    }

    public boolean containsDatapack(){
        return getDatapackFolder() != null;
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
        }
    }

    /**
     * Finds the FallenKingdom datapack directory by locating the folder containing fk.identifier.
     */
    public File getDatapackFolder(){
        File datapackFolder = new File(Bukkit.getWorlds().getFirst().getWorldFolder().getParentFile().getParentFile().getParentFile(), "datapacks");
        if (datapackFolder.exists() && datapackFolder.isDirectory()){
            File[] files = datapackFolder.listFiles();
            if (files != null){
                for (File file : files){
                    if (file.isDirectory()){
                        File[] dpFiles = file.listFiles();
                        if (dpFiles == null) continue;
                        for (File fk : dpFiles){
                            if (fk.getName().equals("fk.identifier")) return file;
                        }
                    }
                }
            }
        }
        return null;
    }

    public void registerItems(){
        itemManager.registerItem(new EnderBag());
    }

    private void enablePlugin() {
        Objective global = Bukkit.getScoreboardManager().getMainScoreboard().getObjective("global");
        if (global == null) return;
        task = new BukkitRunnable() {
            @Override
            public void run() {
                global.getScore("plugin").setScore(1);
            }
        }.runTaskTimer(this, 0L, 400L);

    }

}
