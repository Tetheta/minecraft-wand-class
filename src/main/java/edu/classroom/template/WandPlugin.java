package edu.classroom.template;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class WandPlugin extends JavaPlugin implements Listener {

    private NamespacedKey wandKey;
    private String commandName;

    @Override
    public void onEnable() {
        this.wandKey = new NamespacedKey(this, "classroom_wand");
        this.commandName = getPluginMeta().getName().toLowerCase().replace("wand", "") + "_wand";

        var cmd = getCommand(commandName);
        if (cmd != null) {
            cmd.setExecutor(this);
        }
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info(getPluginMeta().getName() + " enabled! Use /" + commandName);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command!");
            return true;
        }

        // TODO 1: Change Material.BLAZE_ROD to another item (e.g. STICK, AMETHYST_SHARD, TRIDENT)
        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        if (meta != null) {
            // TODO 2: Customize your wand's display name and color!
            meta.displayName(Component.text(player.getName() + "'s Magic Wand", NamedTextColor.GOLD));
            meta.getPersistentDataContainer().set(wandKey, PersistentDataType.BYTE, (byte) 1);
            wand.setItemMeta(meta);
        }

        player.getInventory().addItem(wand);
        player.sendMessage(Component.text("You received your custom wand!", NamedTextColor.GREEN));
        return true;
    }

    @EventHandler
    public void onWandUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(wandKey, PersistentDataType.BYTE)) return;

        Player player = event.getPlayer();
        Location eye = player.getEyeLocation();

        // TODO 3: Customize the wand's special power!
        // Option A: Launch a fireball
        Fireball fireball = player.launchProjectile(Fireball.class);
        fireball.setYield(1.5f);

        // Option B (uncomment to try): Strike lightning where you look!
        // var targetBlock = player.getTargetBlockExact(40);
        // if (targetBlock != null) player.getWorld().strikeLightning(targetBlock.getLocation());

        // Particle & sound effects
        player.getWorld().spawnParticle(Particle.FLAME, eye.add(eye.getDirection().multiply(1.5)), 20, 0.2, 0.2, 0.2, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.2f);
    }
}
