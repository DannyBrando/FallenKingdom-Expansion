package fr.fallenkingdom.fallenKingdomExpansion.commands;

import fr.fallenkingdom.fallenKingdomExpansion.utils.DiscordWebhook;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Report implements CommandExecutor {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final long COOLDOWN_MILLIS = 30_000L;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Commande réservée aux joueurs."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        boolean isBug = sub.equals("bug");
        boolean isIdea = sub.equals("idea") || sub.equals("idee") || sub.equals("suggestion");

        if (!isBug && !isIdea) {
            sendHelp(player);
            return true;
        }

        long now = System.currentTimeMillis();
        long lastUsed = COOLDOWNS.getOrDefault(player.getUniqueId(), 0L);
        if (now - lastUsed < COOLDOWN_MILLIS && !player.isOp()) {
            long remaining = (COOLDOWN_MILLIS - (now - lastUsed)) / 1000;
            player.sendMessage(MM.deserialize("<red>Attends <yellow>" + remaining + "s</yellow> avant d'envoyer un autre retour.</red>"));
            return true;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            sb.append(args[i]).append(" ");
        }
        String reportText = sb.toString().trim();

        if (reportText.length() < 6) {
            player.sendMessage(MM.deserialize("<red>Merci de détailler votre message (au moins 6 caractères).</red>"));
            return true;
        }

        COOLDOWNS.put(player.getUniqueId(), now);

        String categoryKey = isBug ? "BUG" : "IDÉE";
        String categoryColor = isBug ? "<red><bold>[BUG]</bold></red>" : "<gold><bold>[IDÉE]</bold></gold>";

        DiscordWebhook.sendReport(player.getUniqueId(), player.getName(), categoryKey, reportText);

        player.sendMessage(isBug
                ? MM.deserialize("<green>Signalement de bug transmis !</green>")
                : MM.deserialize("<green>Merci pour ta suggestion !</green>"));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.8f);

        Component staffAlert = MM.deserialize(
                "<dark_gray>[<gold>FallenKingdom</gold>]</dark_gray> " + categoryColor + " <yellow><player></yellow> : <white><message></white>",
                Placeholder.unparsed("player", player.getName()),
                Placeholder.unparsed("message", reportText)
        );

        for (Player staff : player.getServer().getOnlinePlayers()) {
            if (staff.isOp()) {
                staff.sendMessage(staffAlert);
                staff.playSound(staff.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.4f, 1.2f);
            }
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(MM.deserialize("<red>Usage : <yellow>/report <bug|idea> <votre description></yellow></red>"));
    }
}
