package fr.fallenkingdom.fallenKingdomExpansion.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ReportTabCompleter implements TabCompleter {

    private static final List<String> BASE_SUGGESTIONS = Arrays.asList("bug", "idea");

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            StringUtil.copyPartialMatches(args[0], BASE_SUGGESTIONS, completions);
            Collections.sort(completions);
            return completions;
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("idea") || args[0].equalsIgnoreCase("idee") || args[0].equalsIgnoreCase("suggestion")) {
                return List.of("<votre_suggestion>");
            }
            if (args[0].equalsIgnoreCase("bug")) {
                return List.of("<explication_du_bug>");
            }
        }

        return Collections.emptyList();
    }
}
