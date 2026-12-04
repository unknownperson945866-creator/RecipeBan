package fun.bloodysmp.recipeban;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public final class RecipeBan extends JavaPlugin implements Listener {
    private final Set<Material> blocked = new TreeSet<>((a, b) -> a.name().compareTo(b.name()));

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadBlocked();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Enabled. Blocking " + blocked.size() + " recipe output(s).");
    }

    private void loadBlocked() {
        blocked.clear();
        for (String name : getConfig().getStringList("blocked-recipes")) {
            Material material = Material.matchMaterial(name);
            if (material == null || !material.isItem()) {
                getLogger().warning("Ignoring invalid item material in config: " + name);
                continue;
            }
            blocked.add(material);
        }
    }

    private boolean isBlocked(ItemStack item) {
        return item != null && !item.getType().isAir() && blocked.contains(item.getType());
    }

    private boolean isBlocked(Recipe recipe) {
        return recipe != null && isBlocked(recipe.getResult());
    }

    private String message(String path) {
        String prefix = getConfig().getString("messages.prefix", "&8[&cRecipeBan&8] ");
        String body = getConfig().getString("messages." + path, "");
        return ChatColor.translateAlternateColorCodes('&', prefix + body);
    }

    private void tell(CommandSender sender, String path) {
        sender.sendMessage(message(path));
    }

    private void tell(CommandSender sender, String path, String material) {
        sender.sendMessage(message(path).replace("%material%", material));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (isBlocked(event.getRecipe())) {
            event.getInventory().setResult(new ItemStack(Material.AIR));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (isBlocked(event.getRecipe())) {
            event.setCancelled(true);
            HumanEntity player = event.getWhoClicked();
            player.sendMessage(message("blocked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        if (isBlocked(event.getInventory().getResult())) {
            event.getInventory().setResult(new ItemStack(Material.AIR));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSmithingTake(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getType() != InventoryType.SMITHING) return;
        if (event.getRawSlot() != 3) return;
        if (isBlocked(event.getCurrentItem())) {
            event.setCancelled(true);
            event.getWhoClicked().sendMessage(message("blocked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFurnaceSmelt(FurnaceSmeltEvent event) {
        if (isBlocked(event.getResult())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCrafter(CrafterCraftEvent event) {
        if (isBlocked(event.getResult())) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("recipeban.admin")) {
            tell(sender, "no-permission");
            return true;
        }
        if (args.length == 0) {
            tell(sender, "usage");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "ban" -> {
                if (args.length != 2) { tell(sender, "usage"); return true; }
                Material material = Material.matchMaterial(args[1]);
                if (material == null || !material.isItem()) {
                    tell(sender, "invalid-material", args[1]);
                    return true;
                }
                if (!blocked.add(material)) {
                    tell(sender, "already-blocked", material.name());
                    return true;
                }
                saveBlocked();
                tell(sender, "now-blocked", material.name());
            }
            case "unban" -> {
                if (args.length != 2) { tell(sender, "usage"); return true; }
                Material material = Material.matchMaterial(args[1]);
                if (material == null || !material.isItem()) {
                    tell(sender, "invalid-material", args[1]);
                    return true;
                }
                if (!blocked.remove(material)) {
                    tell(sender, "not-blocked", material.name());
                    return true;
                }
                saveBlocked();
                tell(sender, "unblocked", material.name());
            }
            case "list" -> {
                if (blocked.isEmpty()) {
                    tell(sender, "list-empty");
                } else {
                    sender.sendMessage(message("list-header").replace("%count%", String.valueOf(blocked.size())));
                    sender.sendMessage(ChatColor.GRAY + blocked.stream().map(Material::name).collect(Collectors.joining(", ")));
                }
            }
            case "reload" -> {
                reloadConfig();
                loadBlocked();
                tell(sender, "reloaded");
            }
            default -> tell(sender, "usage");
        }
        return true;
    }

    private void saveBlocked() {
        getConfig().set("blocked-recipes", blocked.stream().map(Material::name).toList());
        saveConfig();
    }

    public Set<Material> getBlockedMaterials() {
        return Collections.unmodifiableSet(blocked);
    }
}
