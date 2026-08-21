package de.ic.economy.orders;

import java.lang.reflect.Method;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class SeleneItemSearchBridge {
    private SeleneItemSearchBridge() {
    }

    @SuppressWarnings("unchecked")
    public static boolean open(Player player, String query, Consumer<Material> callback) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("SeleneItemSearch");
        if (plugin == null || !plugin.isEnabled()) {
            return false;
        }
        try {
            Method method = plugin.getClass().getMethod("openMaterialSearch", Player.class, String.class, Consumer.class);
            method.invoke(plugin, player, query == null ? "" : query, callback);
            return true;
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }
}
