package dev.redacted.sg.managers;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import java.util.ArrayList;
import dev.redeacted.sg.Main;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class SpectatorManager
{
  public void makeSpec(final Player player)
  {
    for (final Arena arena : Main.getInstance().arenas) {
      if (arena.ingame.contains(player))
      {
        arena.watching.add(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 1000000, 100, true, false), 
          false);
        player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 1000000, 1000, true, false), false);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setGameMode(GameMode.CREATIVE);
        PointManager manager = new PointManager();
        manager.setTotal(player, manager.getTotal(player) + 1);
        for (Player p : arena.getIngame()) {
          p.hidePlayer(player);
        }
        arena.ingame.remove(player);
        new BukkitRunnable()
        {
          public void run()
          {
            if (arena.cleanuptime <= 0)
            {
              player.removePotionEffect(PotionEffectType.INVISIBILITY);
              player.removePotionEffect(PotionEffectType.WEAKNESS);
              arena.watching.remove(player);
              cancel();
              ItemStack watch = new ItemStack(Material.WATCH);
              ItemMeta watchmeta = watch.getItemMeta();
              watchmeta.setDisplayName(
                ChatColor.translateAlternateColorCodes('&', "&8[&aGame Selector&8]"));
              watch.setItemMeta(watchmeta);
              player.getInventory().setItem(4, watch);
              Main.getInstance().newBoard(player);
              player.setGameMode(GameMode.SURVIVAL);
              ByteArrayDataOutput out = ByteStreams.newDataOutput();
              out.writeUTF("Connect");
              out.writeUTF("lobby");
              player.sendPluginMessage(Main.getInstance(), 
                "BungeeCord", out.toByteArray());
            }
          }
        }.runTaskTimer(Main.getInstance(), 5L, 5L);
      }
    }
  }
}
