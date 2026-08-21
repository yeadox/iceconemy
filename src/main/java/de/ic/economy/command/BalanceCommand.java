package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.balance.WalletGui;
import de.ic.economy.util.Texts;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BalanceCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public BalanceCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 && sender instanceof Player player) {
            new WalletGui(plugin, player).open(player);
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("Usage: /bal <player>");
            return true;
        }
        if (sender instanceof Player player && !player.hasPermission("iceconomy.balance.others")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        Optional<UUID> uuid = plugin.balanceService().findPlayer(args[0]);
        if (uuid.isEmpty()) {
            sender.sendMessage(Texts.color("&cPlayer not found."));
            return true;
        }
        sender.sendMessage(Texts.color("&e" + plugin.balanceService().getName(uuid.get()) + " &7has &a"
                + Texts.shortMoney(plugin.balanceService().get(uuid.get()), plugin.currencySymbol())));
        return true;
    }
}
