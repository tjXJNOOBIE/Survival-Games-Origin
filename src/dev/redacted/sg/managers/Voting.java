package dev.redacted.sg.managers;

import java.util.ArrayList;
import dev.redeacted.sg.Main;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Voting
{
  public ArrayList<Player> voted = new ArrayList();
  public int i1;
  public int i2;
  public int i3;
  public int i4;
  public int i5;
  public MapManager map1 = new MapManager("Par72");
  public MapManager map3 = new MapManager("SG4");
  public MapManager map2 = new MapManager("Turbulence");
  public MapManager map4;
  public MapManager map5;
  
  public void vote(Player player, int i)
  {
    if (((Arena)Main.getInstance().arenas.get(0)).joinable) {
      if (this.voted.contains(player))
      {
        player.sendMessage(Main.getInstance().prefix + ChatColor.RED + "You already voted for a map!");
      }
      else
      {
        if ((i > 3) || (i <= 0))
        {
          player.sendMessage(Main.getInstance().prefix + ChatColor.RED + "Please choose between 1-3.");
          return;
        }
        this.voted.add(player);
        
        player.sendMessage(Main.getInstance().prefix + ChatColor.GOLD + "You voted for map " + ChatColor.RED + 
          "#" + i + ChatColor.GOLD + ".");
        if (i == 1) {
          this.i1 += 1;
        } else if (i == 2) {
          this.i2 += 1;
        } else if (i == 3) {
          this.i3 += 1;
        } else if (i == 4) {
          this.i4 += 1;
        } else if (i == 5) {
          this.i5 += 1;
        }
      }
    }
  }
  
  public void newSession() {}
  
  public MapManager getResult()
  {
    if ((this.i1 > this.i2) && (this.i1 > this.i3) && (this.i1 > this.i4) && (this.i1 > this.i5)) {
      return this.map1;
    }
    if ((this.i2 > this.i1) && (this.i2 > this.i3) && (this.i2 > this.i4) && (this.i2 > this.i5)) {
      return this.map2;
    }
    if ((this.i3 > this.i1) && (this.i3 > this.i2) && (this.i3 > this.i4) && (this.i3 > this.i5)) {
      return this.map3;
    }
    if ((this.i4 > this.i1) && (this.i4 > this.i2) && (this.i4 > this.i3) && (this.i4 > this.i5)) {
      return this.map4;
    }
    if ((this.i5 > this.i1) && (this.i5 > this.i2) && (this.i5 > this.i3) && (this.i5 > this.i4)) {
      return this.map5;
    }
    if ((this.i5 == 0) && (this.i4 == 0) && (this.i3 == 0) && (this.i2 == 0) && (this.i1 == 0)) {
      return this.map1;
    }
    return this.map3;
  }
}
