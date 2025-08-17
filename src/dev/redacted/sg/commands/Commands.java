package dev.redacted.sg.commands;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.bukkit.selections.Selection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import dev.redeacted.sg.Main;
import dev.redacted.sg.managers.Arena;
import dev.redeacted.sg.managers.Bounties;
import dev.redeacted.sg.managers.MapManager;
import dev.redeacted.sg.managers.PointManager;
import dev.redacted.sg.managers.SpectatorManager;
import dev.redacted.sg.managers.Sponsor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.ScoreboardManager;

public class Commands
  implements CommandExecutor
{
  public HashMap<String, String> cmddesc = new HashMap();
  public HashMap<Player, Player> confirm2 = new HashMap();
  public HashMap<Player, Integer> confirm = new HashMap();
  
  private String removeLastChar(String str)
  {
    return str.substring(0, str.length() - 1);
  }
  
  public boolean onCommand(CommandSender sender, Command cmd, String arg, String[] args)
  {
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " createarena " + ChatColor.RED + "[arena]", 
      "Create an arena");
    
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " addspawn " + ChatColor.RED + "[arena]", 
      "Add a spawn point to an arena");
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " teleport " + ChatColor.RED + 
      "[arena] [spawn_id]", "Teleport to a certain spawn");
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " join " + ChatColor.RED + "[game_id]", 
      "Join a certain game");
    this.cmddesc.put(
      ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " setby " + ChatColor.RED + "[game_id] [name]", 
      "Set a made by");
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " sethub", "Set the hub");
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " setlobby " + ChatColor.RED + "[arena]", 
      "Set the lobby for a certain arena");
    this.cmddesc.put(ChatColor.RED + "/" + ChatColor.GOLD + cmd.getName() + " arenalist", "See all the arenas");
    Player player;
    if (((cmd.getName().equalsIgnoreCase("disguise")) || (cmd.getName().equalsIgnoreCase("dis")) || 
      (cmd.getName().equalsIgnoreCase("d"))) && 
      (sender.hasPermission("blimp.disguise")) && 
      (!((Arena)Main.getInstance().arenas.get(0)).watching.contains(sender)) && 
      (((Arena)Main.getInstance().arenas.get(0)).joinable))
    {
      Random r = new Random();
      int i = r.nextInt(Main.getInstance().disPlayers.size());
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), 
        "odis " + sender.getName() + " player " + (String)Main.getInstance().disPlayers.get(i));
      sender.sendMessage(Main.getInstance().prefix + "You've been disguised as: " + ChatColor.RED + 
        (String)Main.getInstance().disPlayers.get(i) + ChatColor.GOLD + "!");
      player = (Player)sender;
      player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }
    if (((cmd.getName().equalsIgnoreCase("undisguise")) || (cmd.getName().equalsIgnoreCase("undis")) || 
      (cmd.getName().equalsIgnoreCase("ud"))) && 
      (sender.hasPermission("blimp.disguise")) && 
      (!((Arena)Main.getInstance().arenas.get(0)).watching.contains(sender)) && 
      (((Arena)Main.getInstance().arenas.get(0)).joinable))
    {
      Bukkit.dispatchCommand(Bukkit.getConsoleSender(), 
        "odis " + sender.getName() + " player " + sender.getName());
      sender.sendMessage(Main.getInstance().prefix + "You've been undisguised!");
    }
    if ((cmd.getName().equalsIgnoreCase("setkills")) && 
      (sender.isOp()))
    {
      Player player = Bukkit.getPlayer(args[0]);
      PointManager manager = new PointManager();
      manager.setKills(player, Integer.parseInt(args[1]));
    }
    if ((cmd.getName().equalsIgnoreCase("settotal")) && 
      (sender.isOp()))
    {
      Player player = Bukkit.getPlayer(args[0]);
      PointManager manager = new PointManager();
      manager.setTotal(player, Integer.parseInt(args[1]));
    }
    if ((cmd.getName().equalsIgnoreCase("setwins")) && 
      (sender.isOp()))
    {
      Player player = Bukkit.getPlayer(args[0]);
      PointManager manager = new PointManager();
      manager.setWins(player, Integer.parseInt(args[1]));
    }
    Arena arena;
    if ((cmd.getName().equalsIgnoreCase("spec")) && 
      (args.length > 0))
    {
      final Player player = (Player)sender;
      for (player = Main.getInstance().arenas.iterator(); player.hasNext();)
      {
        arena = (Arena)player.next();
        if (arena.watching.contains(player))
        {
          Player target = Bukkit.getPlayer(args[0]);
          if (arena.getIngame().contains(target))
          {
            player.teleport(target);
            player.addPotionEffect(
              new PotionEffect(PotionEffectType.INVISIBILITY, 1000000, 100, true, false), false);
            player.addPotionEffect(
              new PotionEffect(PotionEffectType.WEAKNESS, 1000000, 1000, true, false), false);
            player.setAllowFlight(true);
            player.setFlying(true);
            new BukkitRunnable()
            {
              public void run()
              {
                if (!player.getGameMode().equals(GameMode.CREATIVE)) {
                  player.setGameMode(GameMode.CREATIVE);
                }
              }
            }.runTaskTimer(Main.getInstance(), 5L, 5L);
          }
        }
      }
    }
    if ((cmd.getName().equalsIgnoreCase("vote")) || (cmd.getName().equalsIgnoreCase("v"))) {
      if (args.length > 0)
      {
        Main.voting.vote((Player)sender, Integer.parseInt(args[0]));
      }
      else if (args.length == 0)
      {
        sender.sendMessage(Main.getInstance().prefix + "Vote using " + ChatColor.DARK_GRAY + "[" + 
          ChatColor.GREEN + "/vote #" + ChatColor.DARK_GRAY + "].");
        sender.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "1 " + ChatColor.DARK_GRAY + "> : " + 
          ChatColor.YELLOW + Main.voting.i1 + ChatColor.GRAY + " Votes " + 
          ChatColor.DARK_GRAY + ": " + ChatColor.BLUE + 
          Main.voting.map1.getMapName());
        
        sender.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "2 " + ChatColor.DARK_GRAY + "> : " + 
          ChatColor.YELLOW + Main.voting.i2 + ChatColor.GRAY + " Votes " + 
          ChatColor.DARK_GRAY + ": " + ChatColor.BLUE + 
          Main.voting.map2.getMapName());
        
        sender.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "3 " + ChatColor.DARK_GRAY + "> : " + 
          ChatColor.YELLOW + Main.voting.i3 + ChatColor.GRAY + " Votes " + 
          ChatColor.DARK_GRAY + ": " + ChatColor.BLUE + 
          Main.voting.map3.getMapName());
      }
    }
    if ((cmd.getName().equalsIgnoreCase("bounty")) && 
      (args.length > 1) && 
      (Bukkit.getPlayer(args[0]) != null)) {
      for (Arena arena : Main.getInstance().arenas) {
        if ((arena.ingame.contains(Bukkit.getPlayer(args[0]))) && 
          (arena.watching.contains(sender)))
        {
          int i = Integer.parseInt(args[1]);
          PointManager manager = new PointManager();
          if (manager.getPoints((Player)sender) >= i)
          {
            manager.takePoints((Player)sender, i);
            Bounties.setBounty(Bukkit.getPlayer(args[0]), Integer.valueOf(i), (Player)sender);
            sender.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + 
              "You have set a bounty on: " + ChatColor.DARK_GREEN + 
              Bukkit.getPlayer(args[0]).getName() + ChatColor.GREEN + "!");
          }
          else
          {
            sender.sendMessage(
              Main.getInstance().prefix + ChatColor.GREEN + "You can't afford this!");
          }
        }
      }
    }
    PointManager manager;
    if (cmd.getName().equalsIgnoreCase("stats"))
    {
      Player p;
      Player p;
      if (args.length == 0) {
        p = (Player)sender;
      } else {
        p = Bukkit.getPlayer(args[0]);
      }
      sender.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + p.getName() + "'s Records");
      manager = new PointManager();
      sender.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + "Points" + ChatColor.DARK_GRAY + ": " + 
        ChatColor.YELLOW + manager.getPoints(p));
      sender.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + "Games (Won/Total)" + ChatColor.DARK_GRAY + 
        ": " + ChatColor.YELLOW + manager.getWins(p) + ChatColor.DARK_GRAY + "/" + ChatColor.YELLOW + 
        manager.getTotal(p));
      sender.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + "Kills" + ChatColor.DARK_GRAY + ": " + 
        ChatColor.YELLOW + manager.getKills(p));
    }
    if (cmd.getName().equalsIgnoreCase("sponsor")) {
      for (Arena arenas : Main.getInstance().arenas) {
        if ((arenas.watching.contains(sender)) && 
          (arenas.ingame.contains(Bukkit.getPlayer(args[0]))))
        {
          Sponsor.players.put((Player)sender, Bukkit.getPlayer(args[0]));
          Sponsor.openMenu((Player)sender);
        }
      }
    }
    if ((cmd.getName().equalsIgnoreCase("leave")) || (cmd.getName().equalsIgnoreCase("hub")) || 
      (cmd.getName().equalsIgnoreCase("lobby"))) {
      for (Arena arenas : Main.getInstance().arenas)
      {
        Player player = (Player)sender;
        Object localObject;
        if (arenas.watching.contains(player))
        {
          Player p2 = player;
          arenas.watching.remove(p2);
          p2.setHealth(20.0D);
          p2.setFoodLevel(20);
          int j = (localObject = p2.getInventory().getContents()).length;
          for (int i = 0; i < j; i++)
          {
            ItemStack i = localObject[i];
            if (i != null)
            {
              p2.getWorld().dropItemNaturally(p2.getLocation(), i);
              p2.getInventory().remove(i);
            }
          }
          if (p2.getInventory().getHelmet() != null) {
            p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getHelmet());
          }
          if (p2.getInventory().getBoots() != null) {
            p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getBoots());
          }
          if (p2.getInventory().getLeggings() != null) {
            p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getLeggings());
          }
          if (p2.getInventory().getChestplate() != null) {
            p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getChestplate());
          }
          p2.getInventory().setHelmet(null);
          p2.getInventory().setBoots(null);
          p2.getInventory().setLeggings(null);
          p2.getInventory().setChestplate(null);
          p2.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
          ByteArrayDataOutput out = ByteStreams.newDataOutput();
          out.writeUTF("Connect");
          out.writeUTF("lobby");
          ((PluginMessageRecipient)sender).sendPluginMessage(Main.getInstance(), "BungeeCord", 
            out.toByteArray());
        }
        if (arenas.ingame.contains(player))
        {
          PointManager manager2 = new PointManager();
          SpectatorManager manager = new SpectatorManager();
          Player p2 = (Player)sender;
          for (localObject = Bukkit.getOnlinePlayers().iterator(); ((Iterator)localObject).hasNext();)
          {
            Player p = (Player)((Iterator)localObject).next();
            p.getWorld().playSound(p.getLocation(), Sound.AMBIENCE_THUNDER, 1.0F, 1.0F);
          }
          for (localObject = Main.getInstance().arenas.iterator(); ((Iterator)localObject).hasNext();)
          {
            Arena arena = (Arena)((Iterator)localObject).next();
            if (arena.getIngame().contains(p2))
            {
              arena.getIngame().remove(p2);
              for (Player player2 : arena.ingame)
              {
                player2.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "Only " + 
                  ChatColor.DARK_GRAY + "[" + ChatColor.GOLD + (arena.ingame.size() - 1) + 
                  ChatColor.DARK_GRAY + "]" + ChatColor.GREEN + " tributes remain!");
                player2.sendMessage(
                  Main.getInstance().prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + 
                  "[" + ChatColor.GOLD + arena.watching.size() + ChatColor.DARK_GRAY + 
                  "]" + ChatColor.GREEN + " spectators watching the game.");
              }
              for (Player player2 : arena.ingame) {
                player2.sendMessage(
                  ChatColor.GOLD + "A cannon can be heard in the distance in memorial for " + 
                  ChatColor.DARK_GREEN + sender.getName() + ChatColor.DARK_GRAY + ".");
              }
              p2.setHealth(20.0D);
              p2.setFoodLevel(20);
              ItemStack[] arrayOfItemStack;
              int m = (arrayOfItemStack = p2.getInventory().getContents()).length;
              for (int k = 0; k < m; k++)
              {
                ItemStack i = arrayOfItemStack[k];
                if (i != null)
                {
                  p2.getWorld().dropItemNaturally(p2.getLocation(), i);
                  p2.getInventory().remove(i);
                }
              }
              if (p2.getInventory().getHelmet() != null) {
                p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getHelmet());
              }
              if (p2.getInventory().getBoots() != null) {
                p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getBoots());
              }
              if (p2.getInventory().getLeggings() != null) {
                p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getLeggings());
              }
              if (p2.getInventory().getChestplate() != null) {
                p2.getWorld().dropItemNaturally(p2.getLocation(), p2.getInventory().getChestplate());
              }
              p2.getInventory().setHelmet(null);
              p2.getInventory().setBoots(null);
              p2.getInventory().setLeggings(null);
              p2.getInventory().setChestplate(null);
              p2.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
              ByteArrayDataOutput out = ByteStreams.newDataOutput();
              out.writeUTF("Connect");
              out.writeUTF("lobby");
              ((PluginMessageRecipient)sender).sendPluginMessage(Main.getInstance(), 
                "BungeeCord", out.toByteArray());
            }
          }
        }
      }
    }
    Bounties bounty;
    if (cmd.getName().equalsIgnoreCase("confirmbounty"))
    {
      Player player = (Player)this.confirm2.get((Player)sender);
      PointManager manager = new PointManager();
      bounty = new Bounties();
      Bounties.setBounty(player, (Integer)this.confirm.get(player), (Player)sender);
      manager.takePoints((Player)sender, ((Integer)this.confirm.get(player)).intValue());
      sender.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "You have set a bounty on: " + 
        ChatColor.DARK_GREEN + this.confirm2.get(sender) + ChatColor.GREEN + "!");
    }
    int i;
    if ((cmd.getName().equalsIgnoreCase("who")) || (cmd.getName().equalsIgnoreCase("list")) || 
      (cmd.getName().equalsIgnoreCase("l")))
    {
      ArrayList<Player> oplayers = new ArrayList();
      for (Player p2 : Bukkit.getOnlinePlayers()) {
        oplayers.add(p2);
      }
      sender.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + "There are " + ChatColor.DARK_GRAY + "[" + 
        ChatColor.GOLD + Bukkit.getOnlinePlayers().size() + ChatColor.DARK_GRAY + "/" + ChatColor.GOLD + 
        Bukkit.getMaxPlayers() + ChatColor.DARK_GRAY + "]" + ChatColor.WHITE + " players online" + 
        ChatColor.DARK_GRAY + ".");
      String s = ChatColor.translateAlternateColorCodes('&', "&8&m-&r &f&lInGame&8: ");
      for (i = 0; i < Bukkit.getOnlinePlayers().size(); i++) {
        s = s + Main.getInstance().getName((Player)oplayers.get(i)) + ChatColor.DARK_GRAY + ", ";
      }
      s = s.substring(0, s.length() - 4);
      
      sender.sendMessage(s);
    }
    if (((cmd.getName().equalsIgnoreCase("crazytaco")) || (cmd.getName().equalsIgnoreCase("crazy")) || 
      (cmd.getName().equalsIgnoreCase("taco")) || (cmd.getName().equalsIgnoreCase("ct"))) && 
      (sender.hasPermission("sg.use")))
    {
      Player p = (Player)sender;
      if (args.length == 0)
      {
        p.playSound(p.getLocation(), Sound.LEVEL_UP, 1.0F, 3.0F);
        sender.sendMessage("   ");
        
        sender.sendMessage(ChatColor.GOLD + "Plugin Commands are shown below");
        sender.sendMessage("   ");
        for (String name : this.cmddesc.keySet())
        {
          sender.sendMessage(getCmdMSG(name, (String)this.cmddesc.get(name)));
          sender.sendMessage("   ");
        }
        sender.sendMessage(ChatColor.GOLD + "Plugin by: " + ChatColor.RED + "SavageCoder " + ChatColor.GOLD + 
          "for " + ChatColor.RED + "CrazyTaco" + ChatColor.GOLD + "!");
        sender.sendMessage("   ");
      }
      else if (args[0].equalsIgnoreCase("createarena"))
      {
        if (args.length > 1)
        {
          String name = args[1];
          WorldEditPlugin worldEditPlugin = null;
          worldEditPlugin = (WorldEditPlugin)Bukkit.getServer().getPluginManager()
            .getPlugin("WorldEdit");
          Player player = (Player)sender;
          Main.getInstance().getConfig().set("arena." + name + ".pos1", 
            worldEditPlugin.getSelection(player).getMinimumPoint());
          Main.getInstance().getConfig().set("arena." + name + ".pos2", 
            worldEditPlugin.getSelection(player).getMaximumPoint());
          List<String> maps = Main.getInstance().getConfig().getStringList("maps");
          maps.add(name);
          Main.getInstance().getConfig().set("maps", maps);
          Main.getInstance().saveConfig();
          sender.sendMessage(
            Main.getInstance().prefix + ChatColor.GOLD + "You've created a arena with the name: " + 
            ChatColor.RED + name + ChatColor.GOLD + "!");
        }
      }
      else if (args[0].equalsIgnoreCase("addspawn"))
      {
        if (args.length > 1)
        {
          MapManager manager = new MapManager(args[1]);
          Player player = (Player)sender;
          manager.addSpawn(player.getLocation());
          sender.sendMessage(Main.getInstance().prefix + ChatColor.GOLD + "You've added a spawn to: " + 
            ChatColor.RED + args[1] + ChatColor.GOLD + ", with the ID: " + ChatColor.RED + 
            manager.spawns.size() + ChatColor.GOLD + "!");
        }
      }
      else
      {
        int i;
        if (args[0].equalsIgnoreCase("teleport"))
        {
          if (args.length > 2)
          {
            Player player = (Player)sender;
            i = Integer.parseInt(args[2]);
            String arena = args[1];
            MapManager manager = new MapManager(arena);
            manager.loadSpawns();
            player.teleport(manager.getSpawn(i - 1));
          }
        }
        else if (args[0].equalsIgnoreCase("join"))
        {
          if (args.length > 1)
          {
            Arena arena = (Arena)Main.getInstance().arenas.get(Integer.parseInt(args[1]));
            arena.joinPlayer((Player)sender);
          }
        }
        else if (args[0].equalsIgnoreCase("arenalist"))
        {
          sender.sendMessage("    ");
          sender.sendMessage(ChatColor.GOLD + "Games are shown below");
          for (Arena arenas : Main.getInstance().arenas)
          {
            sender.sendMessage("    ");
            sender.sendMessage(ChatColor.GOLD + "Map: " + ChatColor.RED + arenas.getMap().MAP_NAME + 
              ChatColor.GOLD + " Joinable: " + ChatColor.RED + arenas.joinable + ChatColor.GOLD + 
              " Players: " + ChatColor.RED + arenas.getIngame().size() + ChatColor.GOLD + 
              " Min players: " + ChatColor.RED + arenas.minPlayers);
          }
          sender.sendMessage("    ");
        }
        else
        {
          Location location;
          if (args[0].equalsIgnoreCase("setlobby"))
          {
            if (args.length > 1)
            {
              Player player = (Player)sender;
              location = player.getLocation();
              Main.getInstance().getConfig().set("arena." + args[1] + ".lobby", location);
              Main.getInstance().saveConfig();
              player.sendMessage(ChatColor.GOLD + "You've set the lobby location for: " + ChatColor.RED + 
                args[1] + ChatColor.GOLD + ".");
            }
          }
          else if (args[0].equalsIgnoreCase("sethub"))
          {
            Player player = (Player)sender;
            Main.getInstance().getConfig().set("locations.lobby", player.getLocation());
            Main.getInstance().saveConfig();
            player.sendMessage(ChatColor.GOLD + "You've set the hub location!");
          }
          else if ((args[0].equalsIgnoreCase("setby")) && 
            (args.length > 2))
          {
            for (Arena arena : Main.getInstance().arenas) {
              if (arena.getID() == Integer.parseInt(args[1])) {
                arena.setBy(args[2]);
              }
            }
          }
        }
      }
    }
    return false;
  }
  
  public String getCmdMSG(String cmd, String desc)
  {
    return ChatColor.GOLD + cmd + ChatColor.RED + " : " + ChatColor.GOLD + desc;
  }
}
