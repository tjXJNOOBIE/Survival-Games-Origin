package dev.redacted.sg.managers;

import java.util.HashMap;
import dev.redeacted.sg.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Bounties
{
  public static HashMap<Player, Integer> bounties = new HashMap();
  
  public static int getBounty(Player player)
  {
    if (!bounties.containsKey(player)) {
      return 0;
    }
    return ((Integer)bounties.get(player)).intValue();
  }
  
  public static boolean hasBounty(Player player)
  {
    return bounties.containsKey(player);
  }
  
  public static void setBounty(Player player, Integer amount, Player by)
  {
    bounties.put(player, amount);
    for (Player p : Bukkit.getOnlinePlayers()) {
      p.sendMessage(Main.getInstance().prefix + ChatColor.DARK_AQUA + "Bounty has been set on " + ChatColor.GRAY + player.getName() + ChatColor.DARK_AQUA + " by " + ChatColor.GRAY + by.getName() + ChatColor.DARK_AQUA + " for " + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + amount + ChatColor.DARK_GRAY + "]" + ChatColor.AQUA + " points" + ChatColor.DARK_GRAY + ".");
    }
  }
  
  public static void claimBounty(Player player)
  {
    if (bounties.containsKey(player))
    {
      PointManager points = new PointManager();
      points.addPoints(player, ((Integer)bounties.get(player)).intValue());
    }
  }
}

