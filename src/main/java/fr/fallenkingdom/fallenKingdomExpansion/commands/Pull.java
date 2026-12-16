package fr.fallenkingdom.fallenKingdomExpansion.commands;

import fr.fallenkingdom.fallenKingdomExpansion.FK;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public class Pull implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.isOp() && !sender.hasPermission("op")) {
            sender.sendMessage(MM.deserialize("<red>Tu n'as pas la permission d'exécuter cette commande.</red>"));
            return true;
        }

        final FK plugin = FK.plugin;
        File datapackFolder = plugin.getDatapackFolder();
        if (datapackFolder == null || !datapackFolder.isDirectory()) {
            sender.sendMessage(MM.deserialize("<red>Dossier du datapack introuvable.</red>"));
            return true;
        }

        sender.sendMessage(MM.deserialize("<gray><i>Récupération des derniers commits du datapack...</i></gray>"));

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("git", "pull")
                        .directory(datapackFolder)
                        .redirectErrorStream(true);

                Process process = pb.start();
                String output = new String(process.getInputStream().readAllBytes()).trim();
                int exitCode = process.waitFor();

                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (exitCode == 0) {
                        plugin.getLogger().info(output);
                        sender.sendMessage(MM.deserialize("<green>Git pull réussi :</green>")
                                .appendNewline()
                                .append(Component.text(output, NamedTextColor.GRAY)));
                    } else {
                        plugin.getLogger().warning(output);
                        sender.sendMessage(MM.deserialize("<red>Erreur lors du git pull (code " + exitCode + ") :</red>")
                                .appendNewline()
                                .append(Component.text(output, NamedTextColor.GRAY)));
                    }
                });
            } catch (Exception e) {
                plugin.getLogger().severe(e.getMessage());
                Bukkit.getScheduler().runTask(plugin, () ->
                        sender.sendMessage(Component.text("Erreur : " + e.getMessage(), NamedTextColor.RED))
                );
            }
        });

        return true;
    }
}
