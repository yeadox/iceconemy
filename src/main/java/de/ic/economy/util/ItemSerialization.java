package de.ic.economy.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

public final class ItemSerialization {
    private ItemSerialization() {
    }

    public static String encode(ItemStack item) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            BukkitObjectOutputStream output = new BukkitObjectOutputStream(bytes);
            output.writeObject(item);
            output.close();
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not serialize item", exception);
        }
    }

    public static ItemStack decode(String data) {
        try {
            ByteArrayInputStream bytes = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream input = new BukkitObjectInputStream(bytes);
            Object object = input.readObject();
            input.close();
            return (ItemStack) object;
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("Could not deserialize item", exception);
        }
    }
}
