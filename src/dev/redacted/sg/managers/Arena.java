package dev.redacted.sg.managers;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;
import java.util.TimeZone;
import net.minecraft.server.v1_8_R3.TileEntityChest;
import dev.redeacted.sg.Main;
import dev.redeacted.sg.other.Cuboid;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

public class Arena
  implements Listener
{
  public Location pos1;
  public Location pos2;
  public ArrayList<Player> ingame = new ArrayList();
  public int minPlayers = 6;
  public int maxPlayers = 24;
  public int countDown = 10;
  public int refillTime = 780;
  public boolean canMove = true;
  public int msg;
  public boolean wr = true;
  public boolean ended = false;
  public int timeremaining = 1800;
  public ArrayList<Inventory> used = new ArrayList();
  public String by = "SavageCoder";
  public ArrayList<Player> watching = new ArrayList();
  public int prelobby = 30;
  public boolean remove;
  public boolean addTime;
  public boolean cleanup;
  public boolean joinable = true;
  public int cleanuptime = 15;
  public int Deathmatch = 180;
  public boolean cancelDeathmatch = false;
  
  public MapManager getMap()
  {
    return this.map;
  }
  
  public void setMap(MapManager map)
  {
    this.map = map;
  }
  
  public int ID = 0;
  public MapManager map;
  
  public Location getPos1()
  {
    return this.pos1;
  }
  
  public void setPos1(Location pos1)
  {
    this.pos1 = pos1;
  }
  
  public Location getPos2()
  {
    return this.pos2;
  }
  
  public void setPos2(Location pos2)
  {
    this.pos2 = pos2;
  }
  
  public ArrayList<Player> getIngame()
  {
    return this.ingame;
  }
  
  public void setIngame(ArrayList<Player> ingame)
  {
    this.ingame = ingame;
  }
  
  public int getMinPlayers()
  {
    return this.minPlayers;
  }
  
  public void setMinPlayers(int minPlayers)
  {
    this.minPlayers = minPlayers;
  }
  
  public int getMaxPlayers()
  {
    return this.maxPlayers;
  }
  
  public void setMaxPlayers(int maxPlayers)
  {
    this.maxPlayers = maxPlayers;
  }
  
  public int getCountDown()
  {
    return this.countDown;
  }
  
  public void setCountDown(int countDown)
  {
    this.countDown = countDown;
  }
  
  public int getID()
  {
    return this.ID;
  }
  
  public void setID(int iD)
  {
    this.ID = iD;
  }
  
  ArrayList<Chest> blocklist = new ArrayList();
  
  public ArrayList<Chest> getChests(Location pos1, Location pos2)
  {
    this.blocklist.clear();
    Cuboid cube = new Cuboid(pos1, pos2);
    for (Block blocks : cube.getBlocks()) {
      if (blocks.getType().equals(Material.CHEST)) {
        this.blocklist.add((Chest)blocks.getState());
      }
    }
    return this.blocklist;
  }
  
  public Arena(Location pos1, Location pos2, String map_name)
  {
    this.pos1 = pos1;
    this.pos2 = pos2;
    
    this.maxPlayers = 24;
    new BukkitRunnable()
    {
      public void run()
      {
        if (Arena.this.getIngame().size() >= Arena.this.minPlayers)
        {
          Arena.this.addTime = true;
          if (Arena.this.prelobby > 0) {
            Arena.this.prelobby -= 1;
          }
        }
        if ((Arena.this.ingame.size() >= Arena.this.minPlayers) && (Arena.this.ingame.size() <= Arena.this.maxPlayers) && (Arena.this.prelobby <= 0))
        {
          cancel();
          new BukkitRunnable()
          {
            public void run()
            {
              if ((Arena.this.ingame.size() <= Arena.this.maxPlayers) && 
                (Arena.this.prelobby <= 0))
              {
                Arena.this.joinable = false;
                if (Arena.this.countDown >= 1)
                {
                  Arena.this.canMove = false;
                  Arena.this.map = Main.voting.getResult();
                  Arena.this.map.loadSpawns();
                  Arena.this.teleportAllToSpawn();
                  Arena.this.map.getSpawn(0).getWorld().setThundering(false);
                  Arena.this.map.getSpawn(0).getWorld().setTime(0L);
                  if (Arena.this.countDown == 10)
                  {
                    Arena.this.newBoard();
                    Arena.this.broadcast(ChatColor.translateAlternateColorCodes('&', 
                      "&8[&e" + Arena.this.countDown + "&8] &cseconds until the games begin!"));
                  }
                  Arena.this.countDown -= 1;
                  if ((Arena.this.countDown <= 5) && (Arena.this.countDown > 1)) {
                    Arena.this.broadcast(ChatColor.translateAlternateColorCodes('&', 
                      "&8[&e" + Arena.this.countDown + "&8] &cseconds until the games begin!"));
                  }
                  if (Arena.this.countDown == 1)
                  {
                    Arena.this.broadcast(ChatColor.translateAlternateColorCodes('&', 
                      "&8[&e" + Arena.this.countDown + "&8] &csecond until the games begin!"));
                    PointManager pm = new PointManager();
                    pm.setIngame(true);
                  }
                }
                if (Arena.this.countDown <= 0)
                {
                  Arena.this.canMove = true;
                  Arena.this.remove = true;
                  
                  Arena.this.broadcast(
                    ChatColor.translateAlternateColorCodes('&', "&3The games have begun!"));
                  Arena.this.broadcast(ChatColor.translateAlternateColorCodes('&', 
                    "&8[&e30&8] &cminutes until deathmatch!"));
                  
                  new BukkitRunnable()
                  {
                    public void run()
                    {
                      if ((Arena.this.ingame.size() <= 3) || (Arena.this.timeremaining <= 0))
                      {
                        Arena.this.startDM();
                        cancel();
                      }
                    }
                  }.runTaskTimer(Main.getInstance(), 10L, 10L);
                  
                  Arena.this.canMove = true;
                  cancel();
                  new BukkitRunnable()
                  {
                    public void run()
                    {
                      if (Arena.this.ingame.size() <= 1)
                      {
                        Arena.this.stopGame();
                        cancel();
                      }
                    }
                  }.runTaskTimer(Main.getInstance(), 20L, 20L);
                  new BukkitRunnable()
                  {
                    public void run()
                    {
                      if (Arena.this.ended) {
                        cancel();
                      }
                      if (Arena.this.timeremaining > 0) {
                        Arena.this.timeremaining -= 1;
                      }
                    }
                  }.runTaskTimer(Main.getInstance(), 20L, 20L);
                  
                  new BukkitRunnable()
                  {
                    public void run()
                    {
                      if (Arena.this.ended)
                      {
                        cancel();
                        return;
                      }
                      if (Arena.this.refillTime == 0)
                      {
                        Arena.this.used.clear();
                        Arena.this.broadcast("The chests are " + ChatColor.RED + "refilled" + 
                          ChatColor.GOLD + "!");
                        cancel();
                      }
                      else
                      {
                        Arena.this.refillTime -= 1;
                      }
                    }
                  }.runTaskTimer(Main.getInstance(), 20L, 20L);
                }
              }
            }
          }.runTaskTimer(Main.getInstance(), 20L, 20L);
        }
      }
    }.runTaskTimer(Main.getInstance(), 20L, 20L);
  }
  
  public void joinPlayer(Player player)
  {
    if ((this.ingame.size() == this.maxPlayers) && (!player.hasPermission("join.priority")) && (this.joinable))
    {
      ByteArrayDataOutput out = ByteStreams.newDataOutput();
      out.writeUTF("Connect");
      out.writeUTF("lobby");
      player.sendPluginMessage(Main.getInstance(), "BungeeCord", 
        out.toByteArray());
    }
    if (Main.getInstance().isJoined(player))
    {
      player.sendMessage(Main.getInstance().prefix + "You are already in a game!");
      return;
    }
    if (this.ingame.contains(player))
    {
      player.sendMessage(Main.getInstance().prefix + "You are already in a game!"); return;
    }
    Player p;
    if ((this.joinable) && (this.ingame.size() == this.maxPlayers) && 
      (player.hasPermission("join.priority"))) {
      while (!this.ingame.contains(player))
      {
        Random rand = new Random();
        p = (Player)this.ingame.get(rand.nextInt(this.maxPlayers));
        if (!p.hasPermission("join.priority"))
        {
          ByteArrayDataOutput out = ByteStreams.newDataOutput();
          out.writeUTF("Connect");
          out.writeUTF("lobby");
          p.sendPluginMessage(Main.getInstance(), "BungeeCord", 
            out.toByteArray());
          player.getInventory().setArmorContents(null);
          player.getInventory().clear();
          newBoardPreLobby1(player);
          this.ingame.add(player);
          player.teleport((Location)Main.getInstance().getConfig().get("arena.Breeze.lobby"));
          player.getInventory().setArmorContents(null);
          player.getInventory().clear();
          player.setExp(0.0F);
        }
      }
    }
    if (this.joinable)
    {
      player.getInventory().setArmorContents(null);
      player.getInventory().clear();
      newBoardPreLobby1(player);
      this.ingame.add(player);
      player.teleport((Location)Main.getInstance().getConfig().get("arena.Breeze.lobby"));
      player.getInventory().setArmorContents(null);
      player.getInventory().clear();
      player.setExp(0.0F);
    }
    else
    {
      player.getInventory().setArmorContents(null);
      player.getInventory().clear();
      this.watching.add(player);
      player.teleport(((Player)this.watching.get(0)).getLocation());
      player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 1000000, 100, true, false), false);
      player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 1000000, 1000, true, false), false);
      player.setAllowFlight(true);
      player.setFlying(true);
      player.setGameMode(GameMode.CREATIVE);
      for (Player p : getIngame()) {
        p.hidePlayer(player);
      }
      player.teleport(this.map.getSpawn(0));
    }
  }
  
  public void broadcast(String MSG)
  {
    for (Player player : this.ingame) {
      player.sendMessage(Main.getInstance().prefix + MSG);
    }
  }
  
  public void teleportAllToSpawn()
  {
    int i = 0;
    this.map.loadSpawns();
    for (Player player : this.ingame)
    {
      player.teleport(this.map.getSpawn(i));
      i++;
    }
  }
  
  public void teleportAllToSpawnDM()
  {
    this.map.loadSpawns();
    
    ((Player)this.ingame.get(0)).teleport(this.map.getSpawn(7));
    ((Player)this.ingame.get(1)).teleport(this.map.getSpawn(15));
    ((Player)this.ingame.get(2)).teleport(this.map.getSpawn(23));
  }
  
  public void startDM()
  {
    new BukkitRunnable()
    {
      int i = 61;
      
      public void run()
      {
        if (Arena.this.getIngame().size() <= 3)
        {
          this.i -= 1;
          if (this.i == 60) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "60" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 30) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "30" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 20) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "20" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 10) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "10" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 5)
          {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "5" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
            this.i -= 1;
          }
          if (this.i == 4) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "4" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 3) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "3" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 2) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "2" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "seconds until deathmatch!");
            }
          }
          if (this.i == 1) {
            for (Player player : Arena.this.ingame) {
              player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + ChatColor.YELLOW + 
                "1" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + "second until deathmatch!");
            }
          }
          if (this.i == 0)
          {
            for (Player player : Arena.this.ingame) {
              Arena.this.deathmatchBoard(player);
            }
            Arena.this.teleportAllToSpawn();
            new BukkitRunnable()
            {
              int i1 = 11;
              
              public void run()
              {
                Arena.this.teleportAllToSpawn();
                this.i1 -= 1;
                if (this.i1 == 10) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(
                      Main.getInstance().prefix + ChatColor.translateAlternateColorCodes('&', 
                      "&4Please allow &8[&e10&8] &4seconds for all players to load the map."));
                  }
                }
                if (this.i1 == 5) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + 
                      ChatColor.YELLOW + "5" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + 
                      "seconds until deathmatch!");
                  }
                }
                if (this.i1 == 4) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + 
                      ChatColor.YELLOW + "4" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + 
                      "seconds until deathmatch!");
                  }
                }
                if (this.i1 == 3) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + 
                      ChatColor.YELLOW + "3" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + 
                      "seconds until deathmatch!");
                  }
                }
                if (this.i1 == 2) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + 
                      ChatColor.YELLOW + "2" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + 
                      "seconds until deathmatch!");
                  }
                }
                if (this.i1 == 1) {
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GRAY + "[" + 
                      ChatColor.YELLOW + "1" + ChatColor.DARK_GRAY + "] " + ChatColor.RED + 
                      "second until deathmatch!");
                  }
                }
                if (this.i1 <= 0)
                {
                  Arena.this.canMove = true;
                  for (Player player : Arena.this.ingame) {
                    player.sendMessage(
                      Main.getInstance().prefix + ChatColor.RED + "Fight to the death!");
                  }
                  cancel();
                  new BukkitRunnable()
                  {
                    int i;
                    
                    public void run()
                    {
                      for (Player player : Arena.this.ingame)
                      {
                        this.i += 1;
                        if (this.i == 3)
                        {
                          this.i = 0;
                          if (Arena.this.map.getSpawn(0).distance(player.getLocation()) >= 30.0D) {
                            player.getWorld().strikeLightning(player.getLocation());
                          }
                        }
                      }
                      if (Arena.this.Deathmatch > 0)
                      {
                        Arena.this.Deathmatch -= 1;
                      }
                      else
                      {
                        Arena.this.stopGame();
                        cancel();
                      }
                    }
                  }.runTaskTimer(Main.getInstance(), 20L, 20L);
                }
              }
            }.runTaskTimer(Main.getInstance(), 20L, 20L);
          }
        }
      }
    }.runTaskTimer(Main.getInstance(), 20L, 20L);
  }
  
  public int getRand(Inventory inv)
  {
    Random rand = new Random();
    int i = rand.nextInt(26);
    if (inv.getItem(i) != null) {
      return getRand(inv);
    }
    return i;
  }
  
  public void fillNormalChests()
  {
    Cuboid cube = new Cuboid(this.pos1, this.pos2);
    for (Block blocks : cube.getBlocks()) {
      if (blocks.getType().equals(Material.CHEST))
      {
        Chest chest = (Chest)blocks.getState();
        if ((!chest.getBlockInventory().getTitle().contains("Tier II")) || 
          (!chest.getBlockInventory().getName().contains("Tier II")))
        {
          try
          {
            Field inventoryField = chest.getClass().getDeclaredField("chest");
            inventoryField.setAccessible(true);
            TileEntityChest teChest = (TileEntityChest)inventoryField.get(chest);
            teChest.a(ChatColor.GREEN + "Tier I Chest");
          }
          catch (Exception localException) {}
          chest.getBlockInventory().clear();
          
          Random rand = new Random();
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.FISHING_ROD) });
          }
          if (rand.nextInt(100) <= 30)
          {
            int i = rand.nextInt(4);
            if (i == 0) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.CARROT));
            } else if (i == 1) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.PORK));
            } else if (i == 1) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.APPLE));
            }
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.BOW));
          }
          if (rand.nextInt(100) <= 45) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.WOOD_SWORD));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.STICK));
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.FEATHER));
          }
          if (rand.nextInt(100) <= 20)
          {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.FLINT) });
            int i = rand.nextInt(4);
            if (i == 0) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.CARROT));
            } else if (i == 1) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.PORK));
            } else if (i == 1) {
              chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
                new ItemStack(Material.APPLE));
            }
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.BOW));
          }
          if (rand.nextInt(100) <= 45) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.WOOD_SWORD));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.STICK));
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().setItem(getRand(chest.getBlockInventory()), 
              new ItemStack(Material.FEATHER));
          }
          if (rand.nextInt(100) <= 20) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.FLINT) });
          }
        }
      }
    }
  }
  
  public void fillTierIIChests()
  {
    Cuboid cube = new Cuboid(this.pos1, this.pos2);
    for (Block blocks : cube.getBlocks()) {
      if (blocks.getType().equals(Material.CHEST))
      {
        Chest chest = (Chest)blocks.getState();
        if ((chest.getBlockInventory().getTitle().contains("Tier II")) || 
          (chest.getBlockInventory().getName().contains("Tier II")))
        {
          try
          {
            Field inventoryField = chest.getClass().getDeclaredField("chest");
            inventoryField.setAccessible(true);
            TileEntityChest teChest = (TileEntityChest)inventoryField.get(chest);
            teChest.a(ChatColor.LIGHT_PURPLE + "Tier II Chest");
          }
          catch (Exception localException) {}
          chest.getBlockInventory().clear();
          
          Random rand = new Random();
          if (rand.nextInt(100) <= 27) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_BOOTS) });
          }
          if (rand.nextInt(100) <= 27) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_LEGGINGS) });
          }
          if (rand.nextInt(100) <= 27) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_CHESTPLATE) });
          }
          if (rand.nextInt(100) <= 27) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_HELMET) });
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.STONE_SWORD) });
          }
          if (rand.nextInt(100) <= 17)
          {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.BOW) });
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.ARROW, 5) });
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLDEN_APPLE) });
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLD_INGOT) });
          }
          if (rand.nextInt(100) <= 15) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_INGOT) });
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.DIAMOND) });
          }
          if (rand.nextInt(100) <= 10) {
            chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.FLINT_AND_STEEL) });
          }
          if (rand.nextInt(100) <= 30)
          {
            int i = rand.nextInt(4);
            if (i == 0) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.CARROT) });
            } else if (i == 1) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.RAW_CHICKEN) });
            } else if (i == 2) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.RAW_BEEF) });
            } else if (i == 3) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.PORK) });
            } else if (i == 1) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.APPLE) });
            } else if (i == 1) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLDEN_CARROT) });
            }
            if (rand.nextInt(100) <= 27) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_BOOTS) });
            }
            if (rand.nextInt(100) <= 27) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_LEGGINGS) });
            }
            if (rand.nextInt(100) <= 27) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_CHESTPLATE) });
            }
            if (rand.nextInt(100) <= 27) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_HELMET) });
            }
            if (rand.nextInt(100) <= 15) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.STONE_SWORD) });
            }
            if (rand.nextInt(100) <= 17)
            {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.BOW) });
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.ARROW, 5) });
            }
            if (rand.nextInt(100) <= 10) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLDEN_APPLE) });
            }
            if (rand.nextInt(100) <= 15) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLD_INGOT) });
            }
            if (rand.nextInt(100) <= 15) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.IRON_INGOT) });
            }
            if (rand.nextInt(100) <= 10) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.DIAMOND) });
            }
            if (rand.nextInt(100) <= 10) {
              chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.FLINT_AND_STEEL) });
            }
            if (rand.nextInt(100) <= 30)
            {
              int i1 = rand.nextInt(4);
              if (i1 == 0) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.CARROT) });
              } else if (i1 == 1) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.RAW_CHICKEN) });
              } else if (i1 == 2) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.RAW_BEEF) });
              } else if (i1 == 3) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.PORK) });
              } else if (i1 == 1) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.APPLE) });
              } else if (i1 == 1) {
                chest.getBlockInventory().addItem(new ItemStack[] { new ItemStack(Material.GOLDEN_CARROT) });
              }
            }
          }
        }
      }
    }
  }
  
  public void stopGame()
  {
    PointManager pm = new PointManager();
    pm.setIngame(false);
    this.cleanup = true;
    for (Player watch : this.watching) {
      cleanupboard(watch);
    }
    PointManager manager = new PointManager();
    manager.setWins((Player)this.ingame.get(0), manager.getWins((Player)this.ingame.get(0)) + 1);
    manager.setTotal((Player)this.ingame.get(0), manager.getWins((Player)this.ingame.get(0)) + 1);
    if (this.ingame.size() > 0)
    {
      for (Player p : Bukkit.getOnlinePlayers())
      {
        p.sendMessage(Main.getInstance().prefix + ChatColor.GREEN + "The games have ended!");
        p.sendMessage(Main.getInstance().prefix + ChatColor.DARK_GREEN + ((Player)this.ingame.get(0)).getName() + 
          ChatColor.GREEN + " has won the Survival Games!");
      }
      for (final Player player : Bukkit.getOnlinePlayers())
      {
        Bounties bounty = new Bounties();
        Bounties.claimBounty((Player)this.ingame.get(0));
        player.getInventory().setArmorContents(null);
        cleanupboard(player);
        new BukkitRunnable()
        {
          public void run()
          {
            if (Arena.this.cleanuptime < 5) {
              for (Player player : Bukkit.getOnlinePlayers())
              {
                ByteArrayDataOutput out = ByteStreams.newDataOutput();
                out.writeUTF("Connect");
                out.writeUTF("lobby");
                player.sendPluginMessage(Main.getInstance(), 
                  "BungeeCord", out.toByteArray());
              }
            }
            if (Arena.this.cleanuptime > 0) {
              Arena.this.cleanuptime -= 1;
            } else {
              Bukkit.shutdown();
            }
          }
        }.runTaskTimer(Main.getInstance(), 20L, 20L);
        this.ended = true;
        new BukkitRunnable()
        {
          public void run()
          {
            for (Entity ent : Arena.this.getMap().getSpawn(0).getWorld().getEntities()) {
              if ((ent instanceof Item)) {
                ent.remove();
              }
            }
            Arena.this.ingame.remove(player);
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("Connect");
            out.writeUTF("lobby");
            Arena arena = new Arena(Arena.this.pos1, Arena.this.pos2, Arena.this.map.MAP_NAME);
            arena.setID(Arena.this.ID);
            Main.getInstance().arenas.add(arena);
            ItemStack watch = new ItemStack(Material.WATCH);
            ItemMeta watchmeta = watch.getItemMeta();
            watchmeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&8[&9Game Selector&8]"));
            watch.setItemMeta(watchmeta);
            player.getInventory().setItem(4, watch);
            player.setScoreboard(null);
            player.setGameMode(GameMode.SURVIVAL);
            player.sendPluginMessage(Main.getInstance(), "BungeeCord", 
              out.toByteArray());
            ((PluginMessageRecipient)Arena.this.ingame.get(0)).sendPluginMessage(Main.getInstance(), 
              "BungeeCord", out.toByteArray());
            Bukkit.shutdown();
            Main.getInstance().arenas.remove(Arena.this);
          }
        }.runTaskLater(Main.getInstance(), 300L);
      }
    }
  }
  
  public String getTime()
  {
    Calendar cal = Calendar.getInstance();
    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM HH:mm");
    return sdf.format(cal.getTime());
  }
  
  public String getDate()
  {
    Calendar cal = Calendar.getInstance();
    SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy");
    return sdf.format(cal.getTime());
  }
  
  public String getAdvancedTime()
  {
    TimeZone timeZone = Calendar.getInstance().getTimeZone();
    
    Calendar cal = Calendar.getInstance();
    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
    return sdf.format(cal.getTime()) + " " + timeZone.getDisplayName(false, 0);
  }
  
  public void newBoard()
  {
    Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
    final Objective obj = board.registerNewObjective("main", "dummy");
    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
    obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9LiveGame &c30:00"));
    Score time = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Time"));
    time.setScore(10);
    
    Score blank2 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "         "));
    blank2.setScore(7);
    
    Score server = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Server"));
    server.setScore(6);
    
    Score blank1 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "            "));
    blank1.setScore(4);
    
    Score playerstag = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Players"));
    playerstag.setScore(3);
    
    final Team Playing = board.registerNewTeam("playing");
    Playing.addEntry(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE).setScore(2);
    
    final Team Watching = board.registerNewTeam("watching");
    Watching.addEntry(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE).setScore(1);
    
    Team date = board.registerNewTeam("date");
    date.addEntry(ChatColor.WHITE.toString());
    date.setSuffix(getDate());
    obj.getScore(ChatColor.WHITE.toString()).setScore(9);
    
    final Team advtime = board.registerNewTeam("advtime");
    advtime.addEntry(ChatColor.GREEN.toString() + ChatColor.WHITE);
    obj.getScore(ChatColor.GREEN.toString() + ChatColor.WHITE).setScore(8);
    
    final Team GlobalOnline = board.registerNewTeam("globalonline");
    GlobalOnline.addEntry(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE);
    obj.getScore(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE).setScore(5);
    for (Player player : this.ingame) {
      player.setScoreboard(board);
    }
    new BukkitRunnable()
    {
      public void run()
      {
        advtime.setSuffix(Arena.this.getAdvancedTime());
        Playing.setSuffix(Arena.this.getIngame().size());
        Watching.setSuffix(Arena.this.watching.size());
        GlobalOnline.setSuffix(Arena.this.getID());
        int minutes = Arena.this.timeremaining / 60;
        int seconds = Arena.this.timeremaining % 60;
        String disMinu = (minutes < 10 ? "0" : "") + minutes;
        String disSec = (seconds < 10 ? "0" : "") + seconds;
        String formattedTime = disMinu + ":" + disSec;
        obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9LiveGame &c" + formattedTime));
      }
    }.runTaskTimer(Main.getInstance(), 10L, 10L);
  }
  
  public void setBy(String name)
  {
    Main.getInstance().getConfig().set("arena." + this.map.MAP_NAME + ".made", name);
    Main.getInstance().saveConfig();
  }
  
  public String getBy()
  {
    return Main.getInstance().getConfig().getString("arena." + this.map.MAP_NAME + ".made");
  }
  
  public void newBoardPreLobby1(Player player)
  {
    Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
    final Objective obj = board.registerNewObjective("main", "dummy");
    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
    obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Lobby"));
    Score time = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Time"));
    time.setScore(9);
    
    Score blank2 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + "         "));
    blank2.setScore(6);
    
    Score server = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Server"));
    server.setScore(5);
    
    Score blank1 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + "            "));
    blank1.setScore(3);
    
    Score playerstag = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Players"));
    playerstag.setScore(2);
    
    final Team Playing = board.registerNewTeam("playing");
    Playing.addEntry(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE).setScore(1);
    
    final Team date = board.registerNewTeam("date");
    date.addEntry(ChatColor.WHITE.toString());
    obj.getScore(ChatColor.WHITE.toString()).setScore(8);
    
    final Team advtime = board.registerNewTeam("advtime");
    advtime.addEntry(ChatColor.GREEN.toString() + ChatColor.WHITE);
    obj.getScore(ChatColor.GREEN.toString() + ChatColor.WHITE).setScore(7);
    
    Team GlobalOnline = board.registerNewTeam("globalonline");
    GlobalOnline.addEntry(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE);
    obj.getScore(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE).setScore(4);
    
    player.setScoreboard(board);
    
    new BukkitRunnable()
    {
      public void run()
      {
        if (Arena.this.remove) {
          cancel();
        }
        Playing.setSuffix(Arena.this.getIngame().size());
        date.setSuffix(Arena.this.getDate());
        advtime.setSuffix(Arena.this.getAdvancedTime());
        if (Arena.this.addTime)
        {
          int minutes = Arena.this.prelobby / 60;
          int seconds = Arena.this.prelobby % 60;
          String disMinu = (minutes < 10 ? "0" : "") + minutes;
          String disSec = (seconds < 10 ? "0" : "") + seconds;
          String formattedTime = disMinu + ":" + disSec;
          obj.setDisplayName(
            ChatColor.translateAlternateColorCodes('&', "&9Lobby " + ChatColor.RED + formattedTime));
        }
        else
        {
          obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Lobby"));
        }
      }
    }.runTaskTimer(Main.getInstance(), 1L, 1L);
  }
  
  public void cleanupboard(Player player)
  {
    Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
    final Objective obj = board.registerNewObjective("main", "dummy");
    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
    obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Clean Up " + ChatColor.RED + "00:15"));
    Score time = obj.getScore(
      Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "�" + ChatColor.WHITE + " Time"));
    time.setScore(10);
    
    Score blank2 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "         "));
    blank2.setScore(7);
    
    Score server = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Server"));
    server.setScore(6);
    
    Score blank1 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "            "));
    blank1.setScore(4);
    
    Score playerstag = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Players"));
    playerstag.setScore(3);
    
    final Team Playing = board.registerNewTeam("playing");
    Playing.addEntry(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE).setScore(1);
    
    final Team Watching = board.registerNewTeam("watching");
    Watching.addEntry(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE).setScore(2);
    
    final Team date = board.registerNewTeam("date");
    date.addEntry(ChatColor.WHITE.toString());
    obj.getScore(ChatColor.WHITE.toString()).setScore(9);
    
    final Team advtime = board.registerNewTeam("advtime");
    advtime.addEntry(ChatColor.GREEN.toString() + ChatColor.WHITE);
    obj.getScore(ChatColor.GREEN.toString() + ChatColor.WHITE).setScore(8);
    
    final Team GlobalOnline = board.registerNewTeam("globalonline");
    GlobalOnline.addEntry(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE);
    obj.getScore(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE).setScore(5);
    
    player.setScoreboard(board);
    
    new BukkitRunnable()
    {
      public void run()
      {
        date.setSuffix(Arena.this.getDate());
        advtime.setSuffix(Arena.this.getAdvancedTime());
        Playing.setSuffix(Arena.this.getIngame().size());
        Watching.setSuffix(Arena.this.watching.size());
        GlobalOnline.setSuffix(Arena.this.getID());
        int minutes = Arena.this.cleanuptime / 60;
        
        int seconds = Arena.this.cleanuptime % 60;
        String disMinu = (minutes < 10 ? "0" : "") + minutes;
        String disSec = (seconds < 10 ? "0" : "") + seconds;
        String formattedTime = disMinu + ":" + disSec;
        obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Clean Up &c" + formattedTime));
      }
    }.runTaskTimer(Main.getInstance(), 1L, 1L);
  }
  
  public void deathmatchBoard(Player player)
  {
    Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
    final Objective obj = board.registerNewObjective("main", "dummy");
    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
    obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Deathmatch " + ChatColor.RED + "03:00"));
    Score time = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Time"));
    time.setScore(10);
    
    Score blank2 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "         "));
    blank2.setScore(7);
    
    Score server = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Server"));
    server.setScore(6);
    
    Score blank1 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "            "));
    blank1.setScore(4);
    
    Score playerstag = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.BLUE + ChatColor.BOLD + "� Players"));
    playerstag.setScore(3);
    
    final Team Playing = board.registerNewTeam("playing");
    Playing.addEntry(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE).setScore(2);
    
    final Team Watching = board.registerNewTeam("watching");
    Watching.addEntry(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Watching: " + ChatColor.WHITE).setScore(1);
    
    final Team date = board.registerNewTeam("date");
    date.addEntry(ChatColor.WHITE.toString());
    obj.getScore(ChatColor.WHITE.toString()).setScore(9);
    
    final Team advtime = board.registerNewTeam("advtime");
    advtime.addEntry(ChatColor.GREEN.toString() + ChatColor.WHITE);
    obj.getScore(ChatColor.GREEN.toString() + ChatColor.WHITE).setScore(8);
    
    final Team GlobalOnline = board.registerNewTeam("globalonline");
    GlobalOnline.addEntry(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE);
    obj.getScore(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE).setScore(5);
    
    player.setScoreboard(board);
    
    new BukkitRunnable()
    {
      public void run()
      {
        date.setSuffix(Arena.this.getDate());
        advtime.setSuffix(Arena.this.getAdvancedTime());
        Playing.setSuffix(Arena.this.getIngame().size());
        Watching.setSuffix(Arena.this.watching.size());
        GlobalOnline.setSuffix(Arena.this.getID());
        int minutes = Arena.this.Deathmatch / 60;
        
        int seconds = Arena.this.Deathmatch % 60;
        String disMinu = (minutes < 10 ? "0" : "") + minutes;
        String disSec = (seconds < 10 ? "0" : "") + seconds;
        String formattedTime = disMinu + ":" + disSec;
        obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&9Deathmatch &c" + formattedTime));
      }
    }.runTaskTimer(Main.getInstance(), 1L, 1L);
  }
}
