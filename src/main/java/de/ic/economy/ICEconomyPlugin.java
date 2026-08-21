package de.ic.economy;

import de.ic.economy.auction.AuctionService;
import de.ic.economy.balboard.BalboardService;
import de.ic.economy.bounty.BountyListener;
import de.ic.economy.bounty.BountyService;
import de.ic.economy.command.AuctionCommand;
import de.ic.economy.command.BalboardCommand;
import de.ic.economy.command.BalTopCommand;
import de.ic.economy.command.BalanceCommand;
import de.ic.economy.command.BountyCommand;
import de.ic.economy.command.EcoCommand;
import de.ic.economy.command.MoneyNametagCommand;
import de.ic.economy.command.OrdersCommand;
import de.ic.economy.command.PayCommand;
import de.ic.economy.command.SellAxeCommand;
import de.ic.economy.command.SellCommand;
import de.ic.economy.command.ShopCommand;
import de.ic.economy.command.WorthCommand;
import de.ic.economy.economy.BalanceService;
import de.ic.economy.economy.PlayerJoinListener;
import de.ic.economy.economy.PriceService;
import de.ic.economy.gui.GuiListener;
import de.ic.economy.input.SignInputService;
import de.ic.economy.nametag.MoneyNametagListener;
import de.ic.economy.nametag.MoneyNametagService;
import de.ic.economy.orders.OrderDeliveryService;
import de.ic.economy.orders.OrderService;
import de.ic.economy.placeholder.EconomyPlaceholderExpansion;
import de.ic.economy.sell.SellAxeListener;
import de.ic.economy.sell.SellAxeService;
import de.ic.economy.shop.ShopService;
import de.ic.economy.util.Texts;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class ICEconomyPlugin extends JavaPlugin {
    private BalanceService balanceService;
    private PriceService priceService;
    private ShopService shopService;
    private AuctionService auctionService;
    private OrderService orderService;
    private OrderDeliveryService orderDeliveryService;
    private BountyService bountyService;
    private MoneyNametagService moneyNametagService;
    private SignInputService signInputService;
    private BalboardService balboardService;
    private SellAxeService sellAxeService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.balanceService = new BalanceService(this);
        this.priceService = new PriceService(this);
        this.shopService = new ShopService(this);
        this.priceService.ensureShopWorths(shopService.allItems());
        this.auctionService = new AuctionService(this);
        this.orderDeliveryService = new OrderDeliveryService(this);
        this.orderService = new OrderService(this);
        this.bountyService = new BountyService(this);
        this.moneyNametagService = new MoneyNametagService(this);
        this.signInputService = new SignInputService(this);
        this.balboardService = new BalboardService(this, balanceService);
        this.sellAxeService = new SellAxeService(this);

        Bukkit.getPluginManager().registerEvents(new GuiListener(), this);
        Bukkit.getPluginManager().registerEvents(signInputService, this);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(balanceService), this);
        Bukkit.getPluginManager().registerEvents(new BountyListener(this), this);
        Bukkit.getPluginManager().registerEvents(new MoneyNametagListener(moneyNametagService, this), this);
        Bukkit.getPluginManager().registerEvents(new SellAxeListener(this), this);
        Bukkit.getOnlinePlayers().forEach(balanceService::touch);
        Bukkit.getOnlinePlayers().forEach(moneyNametagService::applyIfEnabled);
        moneyNametagService.start(this);
        balboardService.start();

        command("shop", new ShopCommand(this));
        command("sell", new SellCommand(this));
        command("pay", new PayCommand(this));
        command("bounty", new BountyCommand(this));
        command("moneynametag", new MoneyNametagCommand(this));
        command("bal", new BalanceCommand(this));
        command("baltop", new BalTopCommand(this));
        command("ah", new AuctionCommand(this));
        command("orders", new OrdersCommand(this));
        command("worth", new WorthCommand(this));
        command("eco", new EcoCommand(this));
        command("balboard", new BalboardCommand(this));
        command("sellaxe", new SellAxeCommand(this));

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new EconomyPlaceholderExpansion(this).register();
            getLogger().info("PlaceholderAPI expansion registered.");
        }
        getLogger().info("ICEconomy enabled.");
    }

    @Override
    public void onDisable() {
        if (auctionService != null) {
            auctionService.save();
        }
        if (orderService != null) {
            orderService.save();
        }
        if (balboardService != null) {
            balboardService.stop();
        }
    }

    public void reloadEconomyConfig() {
        reloadConfig();
        shopService.reload();
        priceService.ensureShopWorths(shopService.allItems());
    }

    private void command(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Command missing from plugin.yml: " + name);
            return;
        }
        command.setExecutor(executor);
    }

    public BalanceService balanceService() {
        return balanceService;
    }

    public PriceService priceService() {
        return priceService;
    }

    public ShopService shopService() {
        return shopService;
    }

    public AuctionService auctionService() {
        return auctionService;
    }

    public OrderService orderService() {
        return orderService;
    }

    public OrderDeliveryService orderDeliveryService() {
        return orderDeliveryService;
    }

    public BountyService bountyService() {
        return bountyService;
    }

    public MoneyNametagService moneyNametagService() {
        return moneyNametagService;
    }

    public SignInputService signInputService() {
        return signInputService;
    }

    public BalboardService balboardService() {
        return balboardService;
    }

    public SellAxeService sellAxeService() {
        return sellAxeService;
    }

    public String currencySymbol() {
        return getConfig().getString("currency-symbol", "$");
    }

    public String guiPrefix() {
        return Texts.color(getConfig().getString("gui.title-prefix", "&6&lIC &8| "));
    }
}
