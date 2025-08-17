package dev.redeacted.sg;

import com.onarandombox.MultiverseCore.MultiverseCore;
import com.onarandombox.MultiverseCore.api.MVWorldManager;
import com.onarandombox.MultiverseCore.api.MultiverseWorld;
import de.robingrether.idisguise.api.DisguiseAPI;
import de.robingrether.idisguise.disguise.PlayerDisguise;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;

import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.PacketPlayInClientCommand;
import net.minecraft.server.v1_8_R3.PacketPlayInClientCommand.EnumClientCommand;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import net.minecraft.server.v1_8_R3.TileEntityChest;
import dev.redacted.sg.commands.Commands;
import dev.redacted.sg.managers.Arena;
import dev.redeacted.sg.managers.Bounties;
import dev.redeacted.sg.managers.PointManager;
import dev.redacted.sg.managers.SpectatorManager;
import dev.redacted.sg.managers.Sponsor;
import dev.redacted.sg.managers.Voting;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Difficulty;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockIgniteEvent.IgniteCause;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;
import ru.tehkode.permissions.PermissionUser;
import ru.tehkode.permissions.bukkit.PermissionsEx;

public class Main
  extends JavaPlugin
  implements Listener
{
  private DisguiseAPI api;
  private static Main instance;
  public String prefix = ChatColor.translateAlternateColorCodes('&', "&8[&6SG&8] &6");
  public ArrayList<Arena> arenas = new ArrayList();
  public int latest = 0;
  public ArrayList<Player> maintance = new ArrayList();
  public HashMap<Player, Player> fire = new HashMap();
  public static Voting voting;
  public static MySQL MySQL = new MySQL("localhost", "3306", "player_data", "root", "redacted");
  public static Connection c = null;
  public String serverName = "SG01";
  public HashMap<Player, Integer> exh = new HashMap();
  public ArrayList<String> disPlayers = new ArrayList();
  
  public void onEnable()
  {
    instance = this;
    try
    {
      c = MySQL.openConnection();
    }
    catch (ClassNotFoundException e)
    {
      e.printStackTrace();
    }
    catch (SQLException e)
    {
      e.printStackTrace();
    }
    voting = new Voting();
    getServer().createWorld(new WorldCreator("ValleysideUniversity"));
    getServer().createWorld(new WorldCreator("Breeze"));
    getServer().createWorld(new WorldCreator("Lobby"));
    getServer().createWorld(new WorldCreator("MCSGLobby"));
    getServer().createWorld(new WorldCreator("Par72"));
    getServer().createWorld(new WorldCreator("SG4"));
    getServer().createWorld(new WorldCreator("Zone85"));
    getServer().createWorld(new WorldCreator("Turbulence"));
    
    Bukkit.getPluginCommand("crazytaco").setExecutor(new Commands());
    Bukkit.getPluginCommand("crazy").setExecutor(new Commands());
    Bukkit.getPluginCommand("disguise").setExecutor(new Commands());
    Bukkit.getPluginCommand("undisguise").setExecutor(new Commands());
    Bukkit.getPluginCommand("dis").setExecutor(new Commands());
    Bukkit.getPluginCommand("undis").setExecutor(new Commands());
    Bukkit.getPluginCommand("taco").setExecutor(new Commands());
    Bukkit.getPluginCommand("ct").setExecutor(new Commands());
    Bukkit.getPluginCommand("spec").setExecutor(new Commands());
    Bukkit.getPluginCommand("l").setExecutor(new Commands());
    Bukkit.getPluginCommand("bounty").setExecutor(new Commands());
    Bukkit.getPluginCommand("confirmbounty").setExecutor(new Commands());
    Bukkit.getPluginCommand("setkills").setExecutor(new Commands());
    Bukkit.getPluginCommand("settotal").setExecutor(new Commands());
    Bukkit.getPluginCommand("setwins").setExecutor(new Commands());
    Bukkit.getPluginCommand("stats").setExecutor(new Commands());
    Bukkit.getPluginCommand("hub").setExecutor(new Commands());
    Bukkit.getPluginCommand("lobby").setExecutor(new Commands());
    Bukkit.getPluginCommand("leave").setExecutor(new Commands());
    Bukkit.getPluginCommand("sponsor").setExecutor(new Commands());
    Bukkit.getPluginCommand("join").setExecutor(new Commands());
    Bukkit.getPluginCommand("v").setExecutor(new Commands());
    Bukkit.getPluginCommand("d").setExecutor(new Commands());
    Bukkit.getPluginCommand("ud").setExecutor(new Commands());
    Bukkit.getPluginCommand("setwins").setExecutor(new Commands());
    Bukkit.getPluginCommand("vote").setExecutor(new Commands());
    Bukkit.getPluginCommand("who").setExecutor(new Commands());
    Bukkit.getPluginCommand("list").setExecutor(new Commands());
    Bukkit.getPluginManager().registerEvents(new Arena(null, null, null), this);
    Bukkit.getPluginManager().registerEvents(new Sponsor(), this);
    MultiverseCore core = (MultiverseCore)Bukkit.getPluginManager().getPlugin("Multiverse-Core");
    this.disPlayers.add("AkinaruK");
    this.disPlayers.add("awesomeminer77");
    this.disPlayers.add("IRON_MATTY");
    this.disPlayers.add("stephencervantes");
    this.disPlayers.add("goonling");
    this.disPlayers.add("Da_Ugliest_Doge");
    this.disPlayers.add("kaca3388");
    this.disPlayers.add("epicdude_2013");
    this.disPlayers.add("itznat");
    this.disPlayers.add("a_alessandro_o");
    this.disPlayers.add("alan_bowman5");
    this.disPlayers.add("Alyyson");
    this.disPlayers.add("Americah");
    this.disPlayers.add("Avidify");
    this.disPlayers.add("Aynike");
    this.disPlayers.add("babyboy1");
    this.disPlayers.add("BabyWoopaah");
    this.disPlayers.add("banaan_pvp");
    this.disPlayers.add("BANG");
    this.disPlayers.add("BardKite");
    this.disPlayers.add("Benderpro");
    this.disPlayers.add("BenjaGamerZ");
    this.disPlayers.add("BENTLEGS");
    this.disPlayers.add("BillyBakvetje");
    this.disPlayers.add("Borusia");
    this.disPlayers.add("cAsTr0");
    this.disPlayers.add("ComanderCalorie");
    this.disPlayers.add("ComboDombito_");
    this.disPlayers.add("craftclan");
    this.disPlayers.add("DadaALAHCHICHA");
    this.disPlayers.add("DELAZE");
    this.disPlayers.add("Demu_");
    this.disPlayers.add("Desure");
    this.disPlayers.add("Deuel");
    this.disPlayers.add("Diontjuuh");
    this.disPlayers.add("Droseh");
    this.disPlayers.add("dxz");
    this.disPlayers.add("Dylaen");
    this.disPlayers.add("eft0000");
    this.disPlayers.add("elu");
    this.disPlayers.add("Emilleh");
    this.disPlayers.add("EmoGirls");
    this.disPlayers.add("enx");
    this.disPlayers.add("EuMonsta");
    this.disPlayers.add("fan2ggvape");
    this.disPlayers.add("Fizzler");
    this.disPlayers.add("FlowDeBarrio");
    this.disPlayers.add("Gamerevans");
    this.disPlayers.add("Geekneess");
    this.disPlayers.add("GFE_Marceh");
    this.disPlayers.add("GHOUS");
    this.disPlayers.add("Glockaroo");
    this.disPlayers.add("Gorbold");
    this.disPlayers.add("Hawkman4PvP");
    this.disPlayers.add("HAXZSE");
    this.disPlayers.add("heySMD");
    this.disPlayers.add("HTG_L");
    this.disPlayers.add("IAM_NepheLzZ");
    this.disPlayers.add("iiHelp");
    this.disPlayers.add("ImJosee_");
    this.disPlayers.add("IMWHITEASSBIHH");
    this.disPlayers.add("Inertials");
    this.disPlayers.add("Intentions1");
    this.disPlayers.add("Intor");
    this.disPlayers.add("Irun4Iron");
    this.disPlayers.add("iTryToScore");
    this.disPlayers.add("ItsATrap_");
    this.disPlayers.add("ItsSammieNL");
    this.disPlayers.add("ItzMegaAlex");
    this.disPlayers.add("iZyeh");
    this.disPlayers.add("Janemba790");
    this.disPlayers.add("Japhy");
    this.disPlayers.add("Jeroff");
    this.disPlayers.add("Jmarlee");
    this.disPlayers.add("JOH_");
    this.disPlayers.add("Join");
    this.disPlayers.add("Jules");
    this.disPlayers.add("Julz_PVP");
    this.disPlayers.add("JustB");
    this.disPlayers.add("KeemstarFanboy");
    this.disPlayers.add("KevinC1");
    this.disPlayers.add("Kevstah");
    this.disPlayers.add("Kinduh");
    this.disPlayers.add("KRONGED");
    this.disPlayers.add("Kyzth");
    this.disPlayers.add("Laugher");
    this.disPlayers.add("LePetitEnfant");
    this.disPlayers.add("Levelink");
    this.disPlayers.add("LickHer");
    this.disPlayers.add("Lonewolf1022");
    this.disPlayers.add("LSTMarcosGamer");
    this.disPlayers.add("Makoosh");
    this.disPlayers.add("MartygamesYT");
    this.disPlayers.add("Matsieee");
    this.disPlayers.add("Mc_KingPvP");
    this.disPlayers.add("Mendocino");
    this.disPlayers.add("mike_vinny");
    this.disPlayers.add("Minedude563");
    this.disPlayers.add("moneyman0178529");
    this.disPlayers.add("MonicaLewinsky");
    this.disPlayers.add("muxx");
    this.disPlayers.add("N9E");
    this.disPlayers.add("NachoConQueso");
    this.disPlayers.add("NaGod");
    this.disPlayers.add("Nerm");
    this.disPlayers.add("Nigrz");
    this.disPlayers.add("NoBruhh");
    this.disPlayers.add("Ocky");
    this.disPlayers.add("Omer14");
    this.disPlayers.add("Oreo_Deadman");
    this.disPlayers.add("OuhSando_");
    this.disPlayers.add("OuhSeBs_");
    this.disPlayers.add("Pastly");
    this.disPlayers.add("please_NoRage");
    this.disPlayers.add("Plutogirl02");
    this.disPlayers.add("PooButton");
    this.disPlayers.add("Pouches");
    this.disPlayers.add("Prodddd");
    this.disPlayers.add("Projectings");
    this.disPlayers.add("Proms");
    this.disPlayers.add("PsychopathClient");
    this.disPlayers.add("Pussing");
    this.disPlayers.add("Qnix");
    this.disPlayers.add("Reqo");
    this.disPlayers.add("SaavagePros");
    this.disPlayers.add("SachaPvP");
    this.disPlayers.add("shrektgf");
    this.disPlayers.add("simonddd");
    this.disPlayers.add("SirEspresso");
    this.disPlayers.add("Skillient");
    this.disPlayers.add("snkiz");
    this.disPlayers.add("Snurkle");
    this.disPlayers.add("soccerdude0801");
    this.disPlayers.add("SpecTRUMP");
    this.disPlayers.add("Spongebob");
    this.disPlayers.add("Spud");
    this.disPlayers.add("Stormzy");
    this.disPlayers.add("StrafeGear");
    this.disPlayers.add("SuicidePlz");
    this.disPlayers.add("SuperDrChappers");
    this.disPlayers.add("Suspendinq");
    this.disPlayers.add("Swub");
    this.disPlayers.add("tabletop");
    this.disPlayers.add("Tacohh");
    this.disPlayers.add("TBNRpleb");
    this.disPlayers.add("TeddyBeertjuh");
    this.disPlayers.add("TG0D");
    this.disPlayers.add("TheDmSlider");
    this.disPlayers.add("timkoensurvival");
    this.disPlayers.add("ToNieKvmil_");
    this.disPlayers.add("TOXIC_RIVEN_MAIN");
    this.disPlayers.add("TRIABt");
    this.disPlayers.add("Twittr");
    this.disPlayers.add("TzR_Chaos");
    this.disPlayers.add("UberBlazer808");
    this.disPlayers.add("uLLiZdAbOzZ");
    this.disPlayers.add("uvinq");
    this.disPlayers.add("v1cuch_k");
    this.disPlayers.add("VASHI_ALT");
    this.disPlayers.add("verzay");
    this.disPlayers.add("VerzideMommy");
    this.disPlayers.add("Victor_PvP");
    this.disPlayers.add("VokixPvP");
    this.disPlayers.add("VoxelMap");
    this.disPlayers.add("Vyzar");
    this.disPlayers.add("Wazted");
    this.disPlayers.add("Weak");
    this.disPlayers.add("WestEagle");
    this.disPlayers.add("Wether");
    this.disPlayers.add("Wills");
    this.disPlayers.add("Xaevit");
    this.disPlayers.add("Xawb");
    this.disPlayers.add("xDuallz");
    this.disPlayers.add("xMarc_");
    this.disPlayers.add("xRubenCL");
    this.disPlayers.add("xwc");
    this.disPlayers.add("xxsaundxx");
    this.disPlayers.add("YELLOWSUPERCAR51");
    this.disPlayers.add("ZE1D");
    this.disPlayers.add("ZephyrGB");
    this.disPlayers.add("Zileh");
    this.disPlayers.add("zImHacking_");
    this.disPlayers.add("Zust");
    this.disPlayers.add("Laectus_Mechanum");
    this.disPlayers.add("MagoCane");
    this.disPlayers.add("Marcusdaawesome");
    this.disPlayers.add("Powdergun");
    this.disPlayers.add("Ryanator2005");
    this.disPlayers.add("Rainbow9Cat");
    this.disPlayers.add("sjt_01");
    this.disPlayers.add("sassybunny128");
    this.disPlayers.add("YoshitecHD");
    this.disPlayers.add("Ahmetilyus");
    this.disPlayers.add("Blupe");
    this.disPlayers.add("bondgirl007");
    this.disPlayers.add("CaptainShadow88");
    this.disPlayers.add("dark_kevin_71");
    this.disPlayers.add("FrenchKitty_YT");
    this.disPlayers.add("GreenBoltGamer");
    this.disPlayers.add("GreenBoltGamer");
    this.disPlayers.add("Lynex99_");
    this.api = ((DisguiseAPI)getServer().getServicesManager().getRegistration(DisguiseAPI.class).getProvider());
    new BukkitRunnable()
    {
      public void run()
      {
        for (Player player : ) {
          if (player.isSprinting()) {
            player.setFoodLevel(player.getFoodLevel() - 1);
          }
        }
      }
    }.runTaskTimer(this, 400L, 400L);
    new BukkitRunnable()
    {
      public void run()
      {
        for (Player player : ) {
          player.setExhaustion(0.0F);
        }
      }
    }.runTaskTimer(this, 3L, 3L);
    new BukkitRunnable()
    {
      public void run()
      {
        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "pex reload");
      }
    }.runTaskTimer(this, 20L, 20L);
    for (MultiverseWorld world : core.getMVWorldManager().getMVWorlds())
    {
      world.setAutoLoad(true);
      world.setDifficulty(Difficulty.EASY);
    }
    saveConfig();
    for (String names : getConfig().getStringList("maps"))
    {
      Arena arena = new Arena((Location)getInstance().getConfig().get("arena." + names + ".pos1"), 
        (Location)getInstance().getConfig().get("arena." + names + ".pos2"), names);
      arena.setID(this.latest);
      this.latest += 1;
      this.arenas.add(arena);
    }
    Iterator localIterator2;
    for (??? = Bukkit.getWorlds().iterator(); ???.hasNext(); localIterator2.hasNext())
    {
      World world = (World)???.next();
      localIterator2 = world.getEntities().iterator(); continue;Entity ent = (Entity)localIterator2.next();
      if ((ent instanceof Item)) {
        ent.remove();
      }
    }
    new BukkitRunnable()
    {
      public void run()
      {
        Iterator localIterator2;
        for (Iterator localIterator1 = Bukkit.getOnlinePlayers().iterator(); localIterator1.hasNext(); localIterator2.hasNext())
        {
          Player player = (Player)localIterator1.next();
          if (player.getWorld().getName().equals("MCSGLobby"))
          {
            player.setFoodLevel(20);
            player.setHealth(20.0D);
          }
          localIterator2 = Main.this.arenas.iterator(); continue;Arena arena = (Arena)localIterator2.next();
          if (arena.watching.contains(player)) {
            player.getInventory().clear();
          }
        }
      }
    }.runTaskTimer(this, 5L, 5L);
    Bukkit.getPluginManager().registerEvents(this, this);
    new BukkitRunnable()
    {
      public void run()
      {
        for (Player p : ) {
          p.getWorld().setDifficulty(Difficulty.EASY);
        }
      }
    }.runTaskTimer(this, 20L, 20L);
    getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
    Sponsor.items.clear();
    Sponsor.items.put(new ItemStack(Material.CAKE), Integer.valueOf(100));
    Sponsor.items.put(new ItemStack(Material.ENDER_PEARL), Integer.valueOf(150));
    Sponsor.items.put(new ItemStack(Material.BOW), Integer.valueOf(100));
    Sponsor.items.put(new ItemStack(Material.ARROW, 5), Integer.valueOf(100));
    ItemStack fs = new ItemStack(Material.FLINT_AND_STEEL);
    Sponsor.items.put(fs, Integer.valueOf(80));
    Sponsor.items.put(new ItemStack(Material.EXP_BOTTLE, 5), Integer.valueOf(100));
    Sponsor.items.put(new ItemStack(Material.PORK), Integer.valueOf(75));
  }
  
  public String aoran(String s)
  {
    if ((s.startsWith("a")) || (s.startsWith("e")) || (s.startsWith("i")) || (s.startsWith("u")) || (s.startsWith("o"))) {
      return "an";
    }
    return "a";
  }
  
  public void report(Player reporter, OfflinePlayer reported, String reason)
  {
    List<String> reportedp = getConfig().getStringList(reporter.getUniqueId() + ".reported");
    if (reportedp.contains(reported.getUniqueId().toString()))
    {
      reporter.sendMessage(ChatColor.translateAlternateColorCodes('&', 
        this.prefix + "&6You already reported: &c" + reported.getName() + "&6!"));
      return;
    }
    reportedp.add(reported.getUniqueId().toString());
    getConfig().set("reports." + reported.getUniqueId(), Integer.valueOf(getReports(reported) + 1));
    getConfig().set(reporter.getUniqueId() + ".reported", reportedp);
    saveConfig();
    reporter.sendMessage(ChatColor.translateAlternateColorCodes('&', 
      new StringBuilder(String.valueOf(this.prefix)).append("&6You reported: &c").append(reported.getName()).append(" &6for: &c").toString()) + reason + ChatColor.GOLD + ".");
    int j;
    int i;
    for (Iterator localIterator = Bukkit.getOnlinePlayers().iterator(); localIterator.hasNext(); i < j)
    {
      Player staff = (Player)localIterator.next();
      PermissionUser user = PermissionsEx.getUser(staff);
      String[] arrayOfString;
      j = (arrayOfString = user.getGroupNames()).length;i = 0; continue;String groups = arrayOfString[i];
      if ((groups.equals("Helper")) || (groups.equals("Admin")) || (groups.equals("Owner")) || (staff.isOp()) || 
        (staff.hasPermission("blimp.report"))) {
        staff.sendMessage(
          ChatColor.translateAlternateColorCodes('&', new StringBuilder(String.valueOf(this.prefix)).append("&c").append(reporter.getName())
          .append(" &6reported: &c").append(reported.getName()).append(" &6for: &c").toString()) + 
          reason + ChatColor.GOLD + ".");
      }
      i++;
    }
  }
  
  public static Main getInstance()
  {
    return instance;
  }
  
  @EventHandler
  public void onQuitWatch(PlayerQuitEvent event)
  {
    for (Arena arenas : this.arenas) {
      if (arenas.watching.contains(event.getPlayer())) {
        arenas.watching.remove(event.getPlayer());
      }
    }
  }
  
  public void dis(Player player)
  {
    Random r = new Random();
    int i = r.nextInt(this.disPlayers.size());
    PlayerDisguise dis = new PlayerDisguise((String)this.disPlayers.get(4), true);
    
    this.api.disguise(player, dis);
  }
  
  @EventHandler
  public void onBreak2(BlockBreakEvent event)
  {
    if (event.getPlayer().getWorld().getName().equals("MCSGLobby")) {
      event.setCancelled(true);
    }
  }
  
  @EventHandler
  public void onPlace2(BlockPlaceEvent event)
  {
    if ((!event.getPlayer().getItemInHand().getType().equals(Material.FLINT_AND_STEEL)) && (!this.maintance.contains(event.getPlayer()))) {
      event.setCancelled(true);
    }
  }
  
  @EventHandler
  public void onDrop3(PlayerDropItemEvent event)
  {
    if (event.getPlayer().getWorld().getName().equals("MCSGLobby")) {
      event.setCancelled(true);
    }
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
  
  @EventHandler
  public void onWeatherChange(WeatherChangeEvent event)
  {
    event.getWorld().setThundering(false);
    event.getWorld().setWeatherDuration(0);
  }
  
  @EventHandler
  public void onInventoryOpenEvent2(InventoryOpenEvent e)
  {
    if (e.getInventory().getType().equals(InventoryType.CHEST)) {
      for (Arena a : this.arenas) {
        if ((a.getIngame().contains(e.getPlayer())) && 
          ((e.getInventory().getName().contains("Tier II")) || (
          (e.getInventory().getTitle().contains("Tier II")) && 
          (e.getInventory().getType().equals(InventoryType.CHEST)))) && 
          (!a.used.contains(e.getInventory())))
        {
          try
          {
            Field inventoryField = e.getInventory().getClass().getDeclaredField("chest");
            inventoryField.setAccessible(true);
            TileEntityChest teChest = (TileEntityChest)inventoryField.get(e.getInventory());
            teChest.a(ChatColor.LIGHT_PURPLE + "Tier II Chest");
          }
          catch (Exception localException) {}
          a.used.add(e.getInventory());
          e.getInventory().clear();
          a.used.add(e.getInventory());
          
          Random rand = new Random();
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.IRON_BOOTS));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.IRON_LEGGINGS));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.IRON_CHESTPLATE));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.IRON_HELMET));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.GOLD_BOOTS));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.GOLD_LEGGINGS));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.GOLD_CHESTPLATE));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.GOLD_HELMET));
          }
          if (rand.nextInt(100) <= 17) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.CHAINMAIL_BOOTS));
          }
          if (rand.nextInt(100) <= 17) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.CHAINMAIL_LEGGINGS));
          }
          if (rand.nextInt(100) <= 17) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.CHAINMAIL_CHESTPLATE));
          }
          if (rand.nextInt(100) <= 17) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.CHAINMAIL_HELMET));
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 17)
          {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.BOW));
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.GOLDEN_APPLE));
          }
          if (rand.nextInt(160) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(160) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.DIAMOND));
          }
          if (rand.nextInt(100) <= 10)
          {
            ItemStack fs = new ItemStack(Material.FLINT_AND_STEEL);
            fs.setDurability((short)(fs.getDurability() - 4));
            e.getInventory().setItem(getRand(e.getInventory()), fs);
          }
          if (rand.nextInt(100) <= 10)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GRILLED_PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_APPLE));
            }
          }
          if (rand.nextInt(100) <= 70)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GRILLED_PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_APPLE));
            }
          }
          if (rand.nextInt(100) <= 70)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GRILLED_PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_APPLE));
            }
          }
          if (rand.nextInt(100) <= 70)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GRILLED_PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.COOKED_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_APPLE));
            }
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 17)
          {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.BOW));
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.GOLDEN_APPLE));
          }
          if (rand.nextInt(160) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(160) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(160) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.DIAMOND));
          }
          if (rand.nextInt(100) <= 80)
          {
            int i = rand.nextInt(4);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.APPLE));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.GOLDEN_CARROT));
            }
          }
        }
      }
    }
  }
  
  @EventHandler
  public void onJoin2(PlayerJoinEvent event)
  {
    if (!((Arena)this.arenas.get(0)).joinable)
    {
      SpectatorManager spec = new SpectatorManager();
      spec.makeSpec(event.getPlayer());
      event.getPlayer().teleport(((Player)((Arena)this.arenas.get(0)).ingame.get(0)).getLocation());
    }
    event.setJoinMessage(ChatColor.BLUE + getName(event.getPlayer()) + ChatColor.GOLD + " has joined");
    final Player player = event.getPlayer();
    player.removePotionEffect(PotionEffectType.INVISIBILITY);
    player.removePotionEffect(PotionEffectType.WEAKNESS);
    player.setGameMode(GameMode.CREATIVE);
    for (Player p : Bukkit.getOnlinePlayers())
    {
      event.getPlayer().showPlayer(p);
      p.showPlayer(event.getPlayer());
    }
    new BukkitRunnable()
    {
      public void run()
      {
        player.teleport((Location)Main.getInstance().getConfig().get("arena.Breeze.lobby"));
      }
    }.runTaskLater(this, 10L);
  }
  
  @EventHandler
  public void onQuit2(PlayerQuitEvent event)
  {
    event.setQuitMessage(ChatColor.BLUE + event.getPlayer().getName() + ChatColor.GOLD + " has left");
  }
  
  @EventHandler
  public void onJoinPoints(PlayerJoinEvent event)
  {
    if (!event.getPlayer().hasPlayedBefore())
    {
      Player player = event.getPlayer();
      PointManager points = new PointManager();
      points.setPoints(player, 100);
    }
  }
  
  @EventHandler
  public void onInventoryOpenEvent(InventoryOpenEvent e)
  {
    if (e.getInventory().getType().equals(InventoryType.CHEST)) {
      for (Arena a : this.arenas) {
        if ((a.getIngame().contains(e.getPlayer())) && 
          ((e.getInventory().getName().contains("Tier I Chest")) || 
          (e.getInventory().getTitle().contains("Tier I Chest")) || (
          (!e.getInventory().getTitle().contains("Tier II")) && 
          (e.getInventory().getType().equals(InventoryType.CHEST)) && (!e.getInventory().getTitle().contains(ChatColor.DARK_GREEN)))) && 
          (!a.used.contains(e.getInventory())))
        {
          try
          {
            Field inventoryField = e.getInventory().getClass().getDeclaredField("chest");
            inventoryField.setAccessible(true);
            TileEntityChest teChest = (TileEntityChest)inventoryField.get(e.getInventory());
            teChest.a(ChatColor.GREEN + "Tier I Chest");
          }
          catch (Exception localException) {}
          a.used.add(e.getInventory());
          e.getInventory().clear();
          Random rand = new Random();
          if (rand.nextInt(100) <= 15)
          {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.FISHING_ROD));
            if (rand.nextInt(100) <= 70)
            {
              int i = rand.nextInt(8);
              if (i == 0) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.CARROT));
              } else if (i == 1) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.COOKED_CHICKEN));
              } else if (i == 2) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.RAW_BEEF));
              } else if (i == 3) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.GOLDEN_CARROT));
              } else if (i == 4) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.GOLDEN_CARROT));
              } else if (i == 5) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.COOKED_BEEF));
              } else if (i == 6) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.GRILLED_PORK));
              } else if (i == 7) {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.COOKED_CHICKEN));
              } else {
                e.getInventory().setItem(getRand(e.getInventory()), 
                  new ItemStack(Material.GOLDEN_APPLE));
              }
            }
          }
          if (rand.nextInt(100) <= 80)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.APPLE));
            }
          }
          if (rand.nextInt(100) <= 80)
          {
            int i = rand.nextInt(8);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 4) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 5) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 6) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 7) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.APPLE));
            }
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.LEATHER_BOOTS));
          }
          if (rand.nextInt(100) <= 35) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.WOOD_AXE));
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.STONE_AXE));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.FLINT));
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.LEATHER_LEGGINGS));
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.LEATHER_CHESTPLATE));
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.LEATHER_HELMET));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.BOW));
          }
          if (rand.nextInt(100) <= 25) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.WOOD_SWORD));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.STICK));
          }
          if (rand.nextInt(160) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.FEATHER));
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.FISHING_ROD));
          }
          if (rand.nextInt(100) <= 60)
          {
            int i = rand.nextInt(4);
            if (i == 0) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.CARROT));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_CHICKEN));
            } else if (i == 2) {
              e.getInventory().setItem(getRand(e.getInventory()), 
                new ItemStack(Material.RAW_BEEF));
            } else if (i == 3) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.PORK));
            } else if (i == 1) {
              e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.APPLE));
            }
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.ARROW, 5));
          }
          if (rand.nextInt(100) <= 10) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.BOW));
          }
          if (rand.nextInt(100) <= 45) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.WOOD_SWORD));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), 
              new ItemStack(Material.STONE_SWORD));
          }
          if (rand.nextInt(100) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.IRON_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.STICK));
          }
          if (rand.nextInt(160) <= 15) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.GOLD_INGOT));
          }
          if (rand.nextInt(100) <= 20) {
            e.getInventory().setItem(getRand(e.getInventory()), new ItemStack(Material.FEATHER));
          }
        }
      }
    }
  }
  
  @EventHandler
  public void onMove(PlayerMoveEvent e)
  {
    for (Arena arenas : this.arenas) {
      if ((arenas.getIngame().contains(e.getPlayer())) && 
        (!arenas.canMove))
      {
        if ((e.getTo().getBlockX() == e.getFrom().getBlockX()) && 
          (e.getTo().getBlockY() == e.getFrom().getBlockY()) && 
          (e.getTo().getBlockZ() == e.getFrom().getBlockZ())) {
          return;
        }
        e.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onJoin(PlayerJoinEvent event)
  {
    Player p = event.getPlayer();
    p.getInventory().clear();
    p.getInventory().setArmorContents(null);
    p.removePotionEffect(PotionEffectType.INVISIBILITY);
    p.removePotionEffect(PotionEffectType.WEAKNESS);
    p.getInventory().clear();
  }
  
  public boolean isJoined(Player player)
  {
    for (Arena arena : getInstance().arenas) {
      if (arena.ingame.contains(player)) {
        return true;
      }
    }
    return false;
  }
  
  public boolean onCommand(CommandSender sender, Command cmd, String arg, String[] args)
  {
    if (cmd.getName().equalsIgnoreCase("report")) {
      if (args.length > 1)
      {
        OfflinePlayer reported = Bukkit.getOfflinePlayer(args[0]);
        String reason = "";
        String[] arrayOfString1;
        int j = (arrayOfString1 = args).length;
        for (int i = 0; i < j; i++)
        {
          String argu = arrayOfString1[i];
          if (argu != args[0]) {
            reason = reason + argu;
          }
        }
        report((Player)sender, reported, reason);
      }
      else
      {
        sender.sendMessage(
          ChatColor.translateAlternateColorCodes('&', this.prefix + "&6Usage: &c/report <player> <reason>"));
      }
    }
    if (cmd.getName().equalsIgnoreCase("punish")) {
      if (args.length > 0)
      {
        if (sender.hasPermission("blimp.punish"))
        {
          OfflinePlayer banning = Bukkit.getOfflinePlayer(args[0]);
          if (banning == sender)
          {
            sender.sendMessage(
              ChatColor.translateAlternateColorCodes('&', this.prefix + "&6You can't punish yourself!"));
            return true;
          }
          Inventory ban = Bukkit.createInventory(null, 9, 
            ChatColor.DARK_GREEN + ChatColor.BOLD + banning.getName());
          
          ItemStack warning = new ItemStack(Material.REDSTONE_BLOCK);
          ItemMeta warningmeta = warning.getItemMeta();
          warningmeta.setDisplayName(ChatColor.DARK_RED + ChatColor.BOLD + "WARNING!");
          Object lore = new ArrayList();
          ((ArrayList)lore).add(ChatColor.RED + "False banning or false muting will get you demoted!");
          ((ArrayList)lore).add(ChatColor.RED + "To prevent getting demoted record hackers");
          ((ArrayList)lore).add(ChatColor.RED + "and take screenshots of players hacking.");
          warningmeta.setLore((List)lore);
          warning.setItemMeta(warningmeta);
          
          ItemStack swearing = new ItemStack(Material.INK_SACK, 1, (short)2);
          ItemMeta swearingmeta = swearing.getItemMeta();
          swearingmeta.setDisplayName(ChatColor.GREEN + "Chat related stuff");
          ArrayList<String> lore1 = new ArrayList();
          lore1.add(ChatColor.YELLOW + "Punishment Type: " + ChatColor.WHITE + "Mute");
          lore1.add(ChatColor.YELLOW + "Length: " + ChatColor.WHITE + "1 Hour");
          swearingmeta.setLore(lore1);
          swearing.setItemMeta(swearingmeta);
          
          ItemStack lighthax = new ItemStack(Material.INK_SACK, 1, (short)11);
          ItemMeta lighthaxmeta = lighthax.getItemMeta();
          lighthaxmeta.setDisplayName(ChatColor.YELLOW + "Abusing glitches");
          ArrayList<String> lore4 = new ArrayList();
          lore4.add(ChatColor.YELLOW + "Punishment Type: " + ChatColor.WHITE + "Ban");
          lore4.add(ChatColor.YELLOW + "Length: " + ChatColor.WHITE + "1 Week");
          lighthaxmeta.setLore(lore4);
          lighthax.setItemMeta(lighthaxmeta);
          
          ItemStack hax = new ItemStack(Material.INK_SACK, 1, (short)1);
          ItemMeta haxmeta = hax.getItemMeta();
          haxmeta.setDisplayName(ChatColor.RED + "Hacking");
          ArrayList<String> lore3 = new ArrayList();
          lore3.add(ChatColor.YELLOW + "Punishment Type: " + ChatColor.WHITE + "Ban");
          lore3.add(ChatColor.YELLOW + "Length: " + ChatColor.WHITE + "Permanent");
          haxmeta.setLore(lore3);
          hax.setItemMeta(haxmeta);
          if (banning.isOnline())
          {
            Player player = (Player)banning;
            ItemStack spec = new ItemStack(Material.BOOK_AND_QUILL, 1);
            ItemMeta specmeta = spec.getItemMeta();
            specmeta.setDisplayName(ChatColor.DARK_AQUA + ChatColor.BOLD + "Player Information");
            ArrayList<String> lore2 = new ArrayList();
            PermissionUser user = PermissionsEx.getUser(player);
            String[] arrayOfString2;
            int m = (arrayOfString2 = user.getGroupNames()).length;
            for (int k = 0; k < m; k++)
            {
              String groups = arrayOfString2[k];
              lore2.add(ChatColor.DARK_AQUA + "Rank: " + ChatColor.WHITE + groups);
            }
            lore2.add(ChatColor.DARK_AQUA + "IP Address: " + ChatColor.WHITE + 
              player.getAddress().getHostName());
            lore2.add(ChatColor.DARK_AQUA + "Location: " + ChatColor.WHITE + "X: " + 
              player.getLocation().getBlockX() + " Y: " + player.getLocation().getBlockY() + 
              " Z: " + player.getLocation().getBlockZ());
            lore2.add(ChatColor.DARK_AQUA + "Times reported: " + ChatColor.WHITE + getReports(banning));
            lore2.add(ChatColor.DARK_AQUA + "Report state: " + getReportState(banning));
            lore2.add(ChatColor.GREEN);
            lore2.add(ChatColor.DARK_AQUA + "Click to teleport to: " + ChatColor.WHITE + 
              player.getName());
            specmeta.setLore(lore2);
            spec.setItemMeta(specmeta);
            spec.setItemMeta(specmeta);
            ban.setItem(8, spec);
          }
          ban.setItem(0, warning);
          ban.setItem(3, swearing);
          ban.setItem(4, lighthax);
          ban.setItem(5, hax);
          Player player = (Player)sender;
          player.openInventory(ban);
        }
      }
      else if ((args.length == 0) || (args.length > 1)) {
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', this.prefix + "&6Usage: &c/punish <player>"));
      }
    }
    if ((cmd.getName().equalsIgnoreCase("speed")) && 
      (sender.isOp()) && 
      (args.length > 0))
    {
      float speed = Float.valueOf(args[0]).floatValue() / 10.0F;
      Player player = (Player)sender;
      player.setFlySpeed(speed);
      player.sendMessage(ChatColor.GREEN + "You've set your fly speed to " + speed + "!");
    }
    if ((cmd.getName().equalsIgnoreCase("maintance")) && 
      (sender.isOp())) {
      if (this.maintance.contains(sender))
      {
        this.maintance.remove(sender);
        sender.sendMessage(ChatColor.RED + "You turned maintance mode off!");
      }
      else
      {
        this.maintance.add((Player)sender);
        sender.sendMessage(ChatColor.GREEN + "You turned maintance mode on!");
      }
    }
    return true;
  }
  
  @EventHandler
  public void onInventory(InventoryClickEvent event)
  {
    if ((event.getInventory().getTitle().contains(ChatColor.DARK_GREEN + ChatColor.BOLD)) && 
      (event.getWhoClicked().hasPermission("blimp.punish")) && 
      (event.getCurrentItem() != null) && (event.getCurrentItem().hasItemMeta()))
    {
      String name = ChatColor.stripColor(event.getInventory().getTitle());
      OfflinePlayer player = Bukkit.getOfflinePlayer(name);
      PermissionUser user = PermissionsEx.getUser((Player)event.getWhoClicked());
      String[] arrayOfString;
      int j = (arrayOfString = user.getGroupNames()).length;
      for (int i = 0; i < j; i++)
      {
        String groups = arrayOfString[i];
        if (event.getCurrentItem().getItemMeta().getDisplayName().contains("Chat")) {
          Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), 
            "tempmute -s " + name + " 1h Chat related stuff.");
        }
        if ((groups.equals("srmod")) || (groups.equals("Owner")) || (event.getWhoClicked().isOp()))
        {
          if (event.getCurrentItem().getItemMeta().getDisplayName().contains("Abusing")) {
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), 
              "tempban -s " + name + " 1w Glitching!");
          }
          if (event.getCurrentItem().getItemMeta().getDisplayName().contains("Hack")) {
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), 
              "ban -s " + name + " Unfair advantage!");
          }
          if ((player.isOnline()) && 
            (event.getCurrentItem().getItemMeta().getDisplayName().contains("Information")))
          {
            Player oplayer = (Player)player;
            event.getWhoClicked().teleport(oplayer);
            event.getWhoClicked().sendMessage(ChatColor.translateAlternateColorCodes('&', 
              this.prefix + "&6We teleported you to: &c" + oplayer.getName() + "&6!"));
          }
        }
        else
        {
          event.getWhoClicked().sendMessage(ChatColor.translateAlternateColorCodes('&', this.prefix + 
            "&6This option is only available for &cSrmods &6to get promoted please contact the &cOwner&6!"));
        }
      }
      event.setCancelled(true);
    }
  }
  
  public int getReports(OfflinePlayer reported)
  {
    return getConfig().getInt("reports." + reported.getUniqueId());
  }
  
  public String getReportState(OfflinePlayer player)
  {
    if (getReports(player) == 0) {
      return ChatColor.GREEN + "Excellent";
    }
    if ((getReports(player) >= 0) && (getReports(player) <= 5)) {
      return ChatColor.DARK_GREEN + "Good";
    }
    if ((getReports(player) > 5) && (getReports(player) <= 15)) {
      return ChatColor.YELLOW + "Decent";
    }
    if ((getReports(player) == 15) && (getReports(player) <= 25)) {
      return ChatColor.RED + "Bad";
    }
    if (getReports(player) > 25) {
      return ChatColor.DARK_RED + "Really Bad";
    }
    return ChatColor.GREEN + "Excellent";
  }
  
  public String getName(Player player)
  {
    String name = player.getName();
    String[] arrayOfString;
    if ((arrayOfString = PermissionsEx.getUser(player).getGroupNames()).length != 0)
    {
      String groups = arrayOfString[0];
      if (groups.equals("mod")) {
        return ChatColor.RED + player.getName();
      }
      if (groups.contains("srmod")) {
        return ChatColor.DARK_RED + player.getName();
      }
      if (groups.contains("admin")) {
        return ChatColor.DARK_RED + ChatColor.BOLD + player.getName();
      }
      if (groups.contains("iron")) {
        return ChatColor.GRAY + player.getName();
      }
      if (groups.contains("gold")) {
        return ChatColor.GOLD + player.getName();
      }
      if (groups.contains("diamond")) {
        return ChatColor.AQUA + player.getName();
      }
      if (groups.contains("owner")) {
        return ChatColor.DARK_RED + ChatColor.BOLD + player.getName();
      }
      if (groups.contains("developer")) {
        return ChatColor.LIGHT_PURPLE + ChatColor.BOLD + player.getName();
      }
      if (groups.contains("vip")) {
        return ChatColor.DARK_PURPLE + player.getName();
      }
      if (groups.contains("special")) {
        return ChatColor.LIGHT_PURPLE + player.getName();
      }
      return ChatColor.BLUE + player.getName();
    }
    return name;
  }
  
  public String getNameChat(String name)
  {
    String[] arrayOfString;
    if ((arrayOfString = PermissionsEx.getUser(Bukkit.getPlayer(name)).getGroupNames()).length != 0)
    {
      String groups = arrayOfString[0];
      if (groups.contains("mod")) {
        return ChatColor.RED + name;
      }
      if (groups.contains("srmod")) {
        return ChatColor.DARK_RED + ChatColor.ITALIC + name;
      }
      if (groups.contains("admin")) {
        return ChatColor.DARK_RED + name;
      }
      if (groups.contains("iron")) {
        return ChatColor.GRAY + name;
      }
      if (groups.contains("gold")) {
        return ChatColor.GOLD + name;
      }
      if (groups.contains("diamond")) {
        return ChatColor.DARK_AQUA + name;
      }
      if (groups.contains("owner")) {
        return ChatColor.DARK_RED + ChatColor.BOLD + name;
      }
      if (groups.contains("developer")) {
        return ChatColor.LIGHT_PURPLE + ChatColor.BOLD + name;
      }
      if (groups.contains("vip")) {
        return ChatColor.DARK_PURPLE + name;
      }
      if (groups.contains("special")) {
        return ChatColor.LIGHT_PURPLE + name;
      }
      return ChatColor.BLUE + name;
    }
    return name;
  }
  
  public String getChatColor(Player player)
  {
    String name = player.getName();
    String[] arrayOfString;
    if ((arrayOfString = PermissionsEx.getUser(player).getGroupNames()).length != 0)
    {
      String groups = arrayOfString[0];
      if (groups.contains("mod")) {
        return ChatColor.AQUA;
      }
      if (groups.contains("srmod")) {
        return ChatColor.AQUA;
      }
      if (groups.contains("admin")) {
        return ChatColor.AQUA;
      }
      if (groups.contains("iron")) {
        return ChatColor.GRAY;
      }
      if (groups.contains("gold")) {
        return ChatColor.GRAY;
      }
      if (groups.contains("diamond")) {
        return ChatColor.RED;
      }
      if (groups.contains("owner")) {
        return ChatColor.AQUA + ChatColor.BOLD;
      }
      if (groups.contains("developer")) {
        return ChatColor.AQUA + ChatColor.BOLD;
      }
      if (groups.contains("vip")) {
        return ChatColor.YELLOW;
      }
      if (groups.contains("special")) {
        return ChatColor.GOLD;
      }
      return ChatColor.GRAY;
    }
    return name;
  }
  
  @EventHandler
  public void onChat(PlayerChatEvent event)
  {
    ArrayList<Player> ingame2 = new ArrayList();
    for (Iterator localIterator1 = this.arenas.iterator(); localIterator1.hasNext(); ???.hasNext())
    {
      Arena arenas = (Arena)localIterator1.next();
      for (Player player : arenas.watching) {
        ingame2.add(player);
      }
      ??? = arenas.ingame.iterator(); continue;Player playing = (Player)???.next();
      ingame2.add(playing);
    }
    for (Player player : Bukkit.getOnlinePlayers()) {
      if (((!ingame2.contains(player)) && (player.getWorld().equals(event.getPlayer().getWorld()))) || 
        (event.getPlayer().getWorld().getName().equals("MCSGLobby")))
      {
        PointManager manager = new PointManager();
        event.setFormat(ChatColor.translateAlternateColorCodes('&', 
          new StringBuilder().append(ChatColor.DARK_GRAY).append("(").append(ChatColor.YELLOW).append(manager.getPoints(event.getPlayer()))
          .append("&8)&c&8&2").append(getName(event.getPlayer())).append("&8: &f").toString()) + 
          getChatColor(event.getPlayer()) + "%2$s");
      }
    }
    for (Arena arena : this.arenas) {
      if (arena.watching.contains(event.getPlayer())) {
        for (Player watching : arena.watching)
        {
          PointManager manager = new PointManager();
          watching.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            new StringBuilder().append(ChatColor.DARK_GRAY).append("(").append(ChatColor.YELLOW).append(manager.getPoints(event.getPlayer()))
            .append("&8)&4SPEC&8:&c&8&2").append(getName(event.getPlayer())).append("&8: &f").toString()) + 
            getChatColor(event.getPlayer()) + event.getMessage());
          event.setCancelled(true);
        }
      }
    }
    label759:
    for (localIterator1 = this.arenas.iterator(); localIterator1.hasNext(); ???.hasNext())
    {
      Arena arena = (Arena)localIterator1.next();
      if ((!arena.getIngame().contains(event.getPlayer())) || 
        (event.getPlayer().getWorld().getName().equals("MCSGLobby"))) {
        break label759;
      }
      ??? = Bukkit.getOnlinePlayers().iterator(); continue;Player player = (Player)???.next();
      if (player.getWorld().equals(event.getPlayer().getWorld()))
      {
        DisguiseAPI api = 
          (DisguiseAPI)getServer().getServicesManager().getRegistration(DisguiseAPI.class).getProvider();
        event.setFormat(ChatColor.translateAlternateColorCodes('&', 
          new StringBuilder().append(ChatColor.DARK_GRAY).append("(").append(ChatColor.YELLOW).append(Bounties.getBounty(player)).append("&8)&c&8&2")
          .append(getName(event.getPlayer())).append("&8: &f").toString()) + 
          getChatColor(event.getPlayer()) + "%2$s");
      }
    }
  }
  
  @EventHandler
  public void onDeath(PlayerDeathEvent event)
  {
    SpectatorManager spec = new SpectatorManager();
    spec.makeSpec(event.getEntity());
    for (Arena arena : this.arenas) {
      if (arena.getIngame().contains(event.getEntity()))
      {
        event.getEntity().setScoreboard(null);
        arena.getIngame().remove(event.getEntity());
        event.getEntity().getWorld().strikeLightningEffect(event.getEntity().getLocation());
        if (arena.getIngame().size() == 1) {
          arena.stopGame();
        }
      }
    }
  }
  
  @EventHandler
  public void onRespawn(PlayerRespawnEvent event)
  {
    for (Arena arena : this.arenas) {
      if (arena.getIngame().contains(event.getPlayer()))
      {
        event.getPlayer().setScoreboard(null);
        arena.getIngame().remove(event.getPlayer());
        event.getPlayer().getWorld().strikeLightningEffect(event.getPlayer().getLocation());
        if (arena.getIngame().size() == 1) {
          arena.stopGame();
        }
        event.getPlayer().sendMessage("   ");
        event.getPlayer().sendMessage(this.prefix + "You have lost.");
        event.getPlayer().sendMessage("   ");
        event.getPlayer().teleport((Location)getInstance().getConfig().get("locations.lobby"));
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
  
  @EventHandler
  public void onLeave(PlayerQuitEvent event)
  {
    for (Arena arenas : getInstance().arenas)
    {
      Player player = event.getPlayer();
      if (arenas.ingame.contains(player))
      {
        PointManager manager2 = new PointManager();
        SpectatorManager manager = new SpectatorManager();
        Player p2 = event.getPlayer();
        for (Player p : Bukkit.getOnlinePlayers()) {
          p.getWorld().playSound(p.getLocation(), Sound.AMBIENCE_THUNDER, 1.0F, 1.0F);
        }
        for (Arena arena : getInstance().arenas) {
          if ((arena.getIngame().contains(p2)) && 
            (!arena.joinable))
          {
            arena.getIngame().remove(p2);
            for (Player player2 : arena.ingame)
            {
              player2.sendMessage(getInstance().prefix + ChatColor.GREEN + "Only " + 
                ChatColor.DARK_GRAY + "[" + ChatColor.GOLD + (arena.ingame.size() - 1) + 
                ChatColor.DARK_GRAY + "]" + ChatColor.GREEN + " tributes remain!");
              player2.sendMessage(
                getInstance().prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + 
                "[" + ChatColor.GOLD + arena.watching.size() + ChatColor.DARK_GRAY + 
                "]" + ChatColor.GREEN + " spectators watching the game.");
            }
            for (Player player2 : arena.ingame) {
              player2.sendMessage(ChatColor.GOLD + 
                "A cannon can be heard in the distance in memorial for " + ChatColor.BLUE + 
                event.getPlayer().getName() + ChatColor.DARK_GRAY + ".");
            }
            p2.setHealth(20.0D);
            p2.setFoodLevel(20);
            ItemStack[] arrayOfItemStack;
            int j = (arrayOfItemStack = p2.getInventory().getContents()).length;
            for (int i = 0; i < j; i++)
            {
              ItemStack i = arrayOfItemStack[i];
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
            p2.teleport((Location)getInstance().getConfig().get("locations.lobby"));
          }
        }
      }
    }
  }
  
  public void newBoard(Player player)
  {
    Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
    final Objective obj = board.registerNewObjective("main", "dummy");
    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
    obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&aLiveGame &c30:00"));
    Score time = obj.getScore(
      Bukkit.getOfflinePlayer(ChatColor.GOLD + ChatColor.BOLD + "�" + ChatColor.WHITE + " Time"));
    time.setScore(9);
    
    Score blank2 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "         "));
    blank2.setScore(6);
    
    Score server = obj.getScore(
      Bukkit.getOfflinePlayer(ChatColor.GOLD + ChatColor.BOLD + "�" + ChatColor.WHITE + " Server"));
    server.setScore(5);
    
    Score blank1 = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GRAY + "            "));
    blank1.setScore(3);
    
    Score playerstag = obj.getScore(Bukkit.getOfflinePlayer(ChatColor.GOLD + ChatColor.BOLD + "� Players"));
    playerstag.setScore(2);
    
    Team Playing = board.registerNewTeam("playing");
    Playing.addEntry(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE);
    obj.getScore(ChatColor.WHITE.toString() + "Playing: " + ChatColor.WHITE).setScore(1);
    
    final Team date = board.registerNewTeam("date");
    date.addEntry(ChatColor.WHITE.toString());
    obj.getScore(ChatColor.WHITE.toString()).setScore(8);
    
    final Team advtime = board.registerNewTeam("advtime");
    advtime.addEntry(ChatColor.GREEN.toString() + ChatColor.WHITE);
    obj.getScore(ChatColor.GREEN.toString() + ChatColor.WHITE).setScore(7);
    
    Team GlobalOnline = board.registerNewTeam("globalonline");
    GlobalOnline.addEntry(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE + "1");
    obj.getScore(ChatColor.DARK_AQUA.toString() + "US" + " " + ChatColor.WHITE).setScore(4);
    
    player.setScoreboard(board);
    
    new BukkitRunnable()
    {
      public void run()
      {
        date.setSuffix(Main.this.getDate());
        advtime.setSuffix(Main.this.getAdvancedTime());
        
        obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&aLobby"));
      }
    }.runTaskTimer(getInstance(), 5L, 5L);
  }
  
  @EventHandler
  public void onDamage(PlayerDeathEvent event)
  {
    event.setDeathMessage("");
    Entity player = event.getEntity();
    if ((player instanceof Player))
    {
      final Player p = event.getEntity();
      getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable()
      {
        public void run()
        {
          if (p.isDead()) {
            ((CraftPlayer)p).getHandle().playerConnection.a(new PacketPlayInClientCommand(PacketPlayInClientCommand.EnumClientCommand.PERFORM_RESPAWN));
          }
        }
      });
      Player killer = event.getEntity().getKiller();
      if (Bounties.hasBounty(event.getEntity()))
      {
        PointManager pm = new PointManager();
        pm.addPoints(killer, ((Integer)Bounties.bounties.get(event.getEntity())).intValue());
        Bounties.bounties.remove(event.getEntity());
      }
      PointManager manager2 = new PointManager();
      manager2.setKills(killer, manager2.getKills(killer) + 1);
      SpectatorManager manager = new SpectatorManager();
      int before = manager2.getPoints(event.getEntity().getKiller());
      manager2.updatePoints(event.getEntity().getKiller(), event.getEntity());
      event.getEntity().getKiller().getWorld().playSound(event.getEntity().getKiller().getLocation(), 
        Sound.AMBIENCE_THUNDER, 1.0F, 1.0F);
      int won = manager2.getPoints(event.getEntity().getKiller()) - before;
      Object localObject;
      for (Iterator localIterator = this.arenas.iterator(); localIterator.hasNext(); ((Iterator)localObject).hasNext())
      {
        Arena arena = (Arena)localIterator.next();
        if (arena.getIngame().contains(event.getEntity()))
        {
          for (localObject = arena.ingame.iterator(); ((Iterator)localObject).hasNext();)
          {
            Player player2 = (Player)((Iterator)localObject).next();
            player2.sendMessage(this.prefix + ChatColor.GREEN + "Only " + ChatColor.DARK_GRAY + "[" + 
              ChatColor.GOLD + (arena.ingame.size() - 1) + ChatColor.DARK_GRAY + "]" + 
              ChatColor.GREEN + " tributes remain!");
            player2.sendMessage(this.prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + "[" + 
              ChatColor.GOLD + (arena.watching.size() + 1) + ChatColor.DARK_GRAY + "]" + 
              ChatColor.GREEN + " spectators watching the game.");
          }
          ((Player)this.fire.get(event.getEntity())).sendMessage(this.prefix + ChatColor.DARK_AQUA + "You've gained " + ChatColor.DARK_GRAY + "[" + 
            ChatColor.GOLD + won + ChatColor.DARK_GRAY + "]" + ChatColor.DARK_AQUA + 
            " points for killing " + ChatColor.BLUE + event.getEntity().getName() + 
            ChatColor.DARK_GRAY + "!");
        }
        localObject = arena.ingame.iterator(); continue;player2 = (Player)((Iterator)localObject).next();
        player2.sendMessage(ChatColor.GOLD + "A cannon can be heard in the distance in memorial for " + 
          ChatColor.BLUE + event.getEntity().getName() + ChatColor.DARK_GRAY + ".");
      }
      manager.makeSpec(p);
      
      p.setHealth(20.0D);
      p.setFoodLevel(20);
      Player player2 = (localObject = p.getInventory().getContents()).length;
      for (Player localPlayer1 = 0; localPlayer1 < player2; localPlayer1++)
      {
        ItemStack i = localObject[localPlayer1];
        if (i != null)
        {
          p.getWorld().dropItemNaturally(p.getLocation(), i);
          p.getInventory().remove(i);
        }
      }
      if (p.getInventory().getHelmet() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getHelmet());
      }
      if (p.getInventory().getBoots() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getBoots());
      }
      if (p.getInventory().getLeggings() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getLeggings());
      }
      if (p.getInventory().getChestplate() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getChestplate());
      }
      p.getInventory().setHelmet(null);
      p.getInventory().setBoots(null);
      p.getInventory().setLeggings(null);
      p.getInventory().setChestplate(null);
      p.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
    }
  }
  
  @EventHandler
  public void onArrowPickup(PlayerPickupItemEvent event)
  {
    Player player = event.getPlayer();
    for (Arena arena : this.arenas) {
      if (arena.watching.contains(player)) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onDrop(PlayerDropItemEvent event)
  {
    Player player = event.getPlayer();
    for (Arena arena : this.arenas) {
      if (arena.watching.contains(player)) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onArrowHit(ProjectileHitEvent event)
  {
    if ((event.getEntity() instanceof Arrow))
    {
      Arrow arrow = (Arrow)event.getEntity();
      arrow.remove();
    }
  }
  
  @EventHandler
  public void onDamage2(PlayerDeathEvent event)
  {
    event.setDeathMessage("");
    if ((event.getEntity() instanceof Player))
    {
      Entity player = event.getEntity();
      if ((event.getEntity().getKiller() instanceof Arrow))
      {
        final Player p = event.getEntity();
        getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable()
        {
          public void run()
          {
            if (p.isDead()) {
              ((CraftPlayer)p).getHandle().playerConnection.a(new PacketPlayInClientCommand(PacketPlayInClientCommand.EnumClientCommand.PERFORM_RESPAWN));
            }
          }
        });
        Player killer = (Player)((Arrow)event.getEntity().getKiller()).getShooter();
        if (Bounties.hasBounty(event.getEntity()))
        {
          PointManager pm = new PointManager();
          pm.addPoints(killer, ((Integer)Bounties.bounties.get(event.getEntity())).intValue());
          Bounties.bounties.remove(event.getEntity());
        }
        Player damager = (Player)((Arrow)event.getEntity().getKiller()).getShooter();
        Arrow a = (Arrow)event.getEntity().getKiller();
        
        PointManager manager2 = new PointManager();
        manager2.setKills(killer, manager2.getKills(killer) + 1);
        SpectatorManager manager = new SpectatorManager();
        int before = manager2.getPoints((Player)a.getShooter());
        manager2.updatePoints((Player)a.getShooter(), event.getEntity());
        int won = manager2.getPoints((Player)a.getShooter()) - before;
        damager.getLocation().getWorld().playSound(damager.getLocation(), Sound.AMBIENCE_THUNDER, 1.0F, 1.0F);
        Object localObject;
        for (Iterator localIterator = this.arenas.iterator(); localIterator.hasNext(); ((Iterator)localObject).hasNext())
        {
          Arena arena = (Arena)localIterator.next();
          if (arena.getIngame().contains(event.getEntity()))
          {
            for (localObject = arena.ingame.iterator(); ((Iterator)localObject).hasNext();)
            {
              Player player2 = (Player)((Iterator)localObject).next();
              player2.sendMessage(this.prefix + ChatColor.GREEN + "Only " + ChatColor.DARK_GRAY + "[" + 
                ChatColor.GOLD + (arena.ingame.size() - 1) + ChatColor.DARK_GRAY + "]" + 
                ChatColor.GREEN + " tributes remain!");
              player2.sendMessage(this.prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + "[" + 
                ChatColor.GOLD + (arena.watching.size() + 1) + ChatColor.DARK_GRAY + "]" + 
                ChatColor.GREEN + " spectators watching the game.");
            }
            ((Player)this.fire.get(event.getEntity())).sendMessage(this.prefix + ChatColor.DARK_AQUA + "You've gained " + ChatColor.DARK_GRAY + "[" + 
              ChatColor.GOLD + won + ChatColor.DARK_GRAY + "]" + ChatColor.DARK_AQUA + 
              " points for killing " + ChatColor.BLUE + event.getEntity().getName() + 
              ChatColor.DARK_GRAY + "!");
          }
          localObject = arena.ingame.iterator(); continue;player2 = (Player)((Iterator)localObject).next();
          player2.sendMessage(ChatColor.GOLD + "A cannon can be heard in the distance in memorial for " + 
            ChatColor.BLUE + event.getEntity().getName() + ChatColor.DARK_GRAY + ".");
        }
        manager.makeSpec(event.getEntity());
        p.setHealth(20.0D);
        p.setFoodLevel(20);
        Player player2 = (localObject = p.getInventory().getContents()).length;
        for (Player localPlayer1 = 0; localPlayer1 < player2; localPlayer1++)
        {
          ItemStack i = localObject[localPlayer1];
          if (i != null)
          {
            p.getWorld().dropItemNaturally(p.getLocation(), i);
            p.getInventory().remove(i);
          }
        }
        if (p.getInventory().getHelmet() != null) {
          p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getHelmet());
        }
        if (p.getInventory().getBoots() != null) {
          p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getBoots());
        }
        if (p.getInventory().getLeggings() != null) {
          p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getLeggings());
        }
        if (p.getInventory().getChestplate() != null) {
          p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getChestplate());
        }
        p.getInventory().setHelmet(null);
        p.getInventory().setBoots(null);
        p.getInventory().setLeggings(null);
        p.getInventory().setChestplate(null);
        p.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
      }
    }
  }
  
  Inventory inv = Bukkit.createInventory(null, 54, ChatColor.GREEN + "Game Selector");
  
  @EventHandler
  public void onClick(PlayerInteractEvent event)
  {
    if ((event.getPlayer().getItemInHand().getItemMeta().hasDisplayName()) && 
      (event.getPlayer().getItemInHand().getItemMeta().getDisplayName().contains("Game Selector")))
    {
      if ((event.getAction().equals(Action.RIGHT_CLICK_AIR)) || 
        (event.getAction().equals(Action.RIGHT_CLICK_BLOCK)))
      {
        this.inv.clear();
        for (Arena arenas : this.arenas)
        {
          if (arenas.getIngame().size() >= 24)
          {
            ItemStack item = new ItemStack(Material.STAINED_CLAY, 1, (short)0, Byte.valueOf((byte)4));
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.RED + "SG" + arenas.getID());
            ArrayList<String> lore = new ArrayList();
            lore.add(ChatColor.GRAY + "Players: " + arenas.getIngame().size());
            meta.setLore(lore);
            item.setItemMeta(meta);
            item.setAmount(arenas.getIngame().size());
            this.inv.addItem(new ItemStack[] { item });
          }
          if (!arenas.joinable)
          {
            ItemStack item = new ItemStack(Material.STAINED_CLAY, 1, (short)0, Byte.valueOf((byte)14));
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.RED + "SG" + arenas.getID());
            ArrayList<String> lore = new ArrayList();
            lore.add(ChatColor.GRAY + "Players: " + arenas.getIngame().size());
            meta.setLore(lore);
            item.setItemMeta(meta);
            item.setAmount(arenas.getIngame().size());
            this.inv.addItem(new ItemStack[] { item });
          }
          else
          {
            ItemStack item = new ItemStack(Material.STAINED_CLAY, 1, (short)0, Byte.valueOf((byte)5));
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "SG" + arenas.getID());
            ArrayList<String> lore = new ArrayList();
            lore.add(ChatColor.GRAY + "Players: " + arenas.getIngame().size());
            meta.setLore(lore);
            item.setItemMeta(meta);
            item.setAmount(arenas.getIngame().size());
            this.inv.addItem(new ItemStack[] { item });
          }
        }
      }
      event.getPlayer().openInventory(this.inv);
    }
  }
  
  @EventHandler
  public void onSpawn(CreatureSpawnEvent event)
  {
    event.setCancelled(true);
  }
  
  @EventHandler
  public void onJoin3(final PlayerJoinEvent event)
  {
    ((Arena)this.arenas.get(0)).joinPlayer(event.getPlayer());
    new BukkitRunnable()
    {
      public void run()
      {
        if (event.getPlayer().getWorld().getName().equals("MCSGLobby")) {
          event.getPlayer().teleport((Location)Main.getInstance().getConfig().get("arena.Breeze.lobby"));
        }
      }
    }.runTaskLater(this, 5L);
  }
  
  @EventHandler
  public void onQuit(PlayerQuitEvent event)
  {
    Player p2 = event.getPlayer();
    for (Arena arena : getInstance().arenas) {
      if (arena.getIngame().contains(p2))
      {
        arena.getIngame().remove(p2);
        for (Player player2 : arena.ingame)
        {
          player2.sendMessage(getInstance().prefix + ChatColor.GREEN + "Only " + ChatColor.DARK_GRAY + 
            "[" + ChatColor.GOLD + (arena.ingame.size() - 1) + ChatColor.DARK_GRAY + "]" + 
            ChatColor.GREEN + " tributes remain!");
          player2.sendMessage(getInstance().prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + 
            "[" + ChatColor.GOLD + arena.watching.size() + ChatColor.DARK_GRAY + "]" + 
            ChatColor.GREEN + " spectators watching the game.");
        }
        for (Player player2 : arena.ingame) {
          player2.sendMessage(ChatColor.GOLD + "A cannon can be heard in the distance in memorial for " + 
            ChatColor.BLUE + event.getPlayer().getName() + ChatColor.DARK_GRAY + ".");
        }
        p2.setHealth(20.0D);
        p2.setFoodLevel(20);
        ItemStack[] arrayOfItemStack;
        int j = (arrayOfItemStack = p2.getInventory().getContents()).length;
        for (int i = 0; i < j; i++)
        {
          ItemStack i = arrayOfItemStack[i];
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
        p2.teleport((Location)getInstance().getConfig().get("locations.lobby"));
      }
    }
  }
  
  @EventHandler
  public void onInteract(InventoryClickEvent event)
  {
    if (event.getInventory().getTitle().contains("Game Selector"))
    {
      ItemStack item = event.getCurrentItem();
      if (item.getType().equals(Material.STAINED_CLAY))
      {
        event.setCancelled(true);
        int id = 
          Integer.parseInt(ChatColor.stripColor(item.getItemMeta().getDisplayName().replaceAll("SG", "")));
        ((Arena)this.arenas.get(id)).joinPlayer((Player)event.getWhoClicked());
      }
      event.setCancelled(true);
    }
  }
  
  @EventHandler
  public void onPhysics(BlockPhysicsEvent event)
  {
    if (event.getBlock().getType().equals(Material.VINE)) {
      event.setCancelled(true);
    }
  }
  
  @EventHandler
  public void onPlayerInteract(PlayerInteractEvent event)
  {
    for (final Arena arena : this.arenas) {
      if (arena.getIngame().contains(event.getPlayer()))
      {
        Player player = event.getPlayer();
        if ((event.getAction() == Action.LEFT_CLICK_BLOCK) && 
          (player.getTargetBlock(null, 5).getType() == Material.FIRE))
        {
          final Location loc = player.getTargetBlock(null, 5).getLocation();
          new BukkitRunnable()
          {
            public void run()
            {
              if (arena.cleanup)
              {
                loc.getBlock().setType(Material.AIR);
                cancel();
              }
            }
          }.runTaskTimer(this, 20L, 20L);
        }
      }
    }
  }
  
  @EventHandler
  public void onBreak() {}
  
  @EventHandler
  public void onEntityDeath(EntityDeathEvent event)
  {
    Entity ent = event.getEntity();
    EntityDamageEvent ede = ent.getLastDamageCause();
    EntityDamageEvent.DamageCause dc = ede.getCause();
    if ((((ent instanceof Player)) && (dc == EntityDamageEvent.DamageCause.FIRE_TICK)) || (((ent instanceof Player)) && (dc == EntityDamageEvent.DamageCause.FIRE)))
    {
      final Player p = (Player)ent;
      getServer().getScheduler().scheduleSyncDelayedTask(this, new Runnable()
      {
        public void run()
        {
          if (p.isDead()) {
            ((CraftPlayer)p).getHandle().playerConnection.a(new PacketPlayInClientCommand(PacketPlayInClientCommand.EnumClientCommand.PERFORM_RESPAWN));
          }
        }
      });
      Player killer = (Player)this.fire.get(event.getEntity());
      if (Bounties.hasBounty((Player)event.getEntity()))
      {
        PointManager pm = new PointManager();
        pm.addPoints(killer, ((Integer)Bounties.bounties.get(event.getEntity())).intValue());
        Bounties.bounties.remove(event.getEntity());
      }
      Player damager = (Player)((Arrow)event.getEntity().getKiller()).getShooter();
      Arrow a = (Arrow)event.getEntity().getKiller();
      
      PointManager manager2 = new PointManager();
      manager2.setKills(killer, manager2.getKills(killer) + 1);
      SpectatorManager manager = new SpectatorManager();
      int before = manager2.getPoints((Player)a.getShooter());
      manager2.updatePoints((Player)a.getShooter(), (Player)event.getEntity());
      int won = manager2.getPoints((Player)a.getShooter()) - before;
      damager.getLocation().getWorld().playSound(damager.getLocation(), Sound.AMBIENCE_THUNDER, 1.0F, 1.0F);
      Object localObject;
      for (Iterator localIterator = this.arenas.iterator(); localIterator.hasNext(); ((Iterator)localObject).hasNext())
      {
        Arena arena = (Arena)localIterator.next();
        if (arena.getIngame().contains(event.getEntity()))
        {
          for (localObject = arena.ingame.iterator(); ((Iterator)localObject).hasNext();)
          {
            Player player2 = (Player)((Iterator)localObject).next();
            player2.sendMessage(this.prefix + ChatColor.GREEN + "Only " + ChatColor.DARK_GRAY + "[" + 
              ChatColor.GOLD + (arena.ingame.size() - 1) + ChatColor.DARK_GRAY + "]" + 
              ChatColor.GREEN + " tributes remain!");
            player2.sendMessage(this.prefix + ChatColor.GREEN + "There are " + ChatColor.DARK_GRAY + "[" + 
              ChatColor.GOLD + (arena.watching.size() + 1) + ChatColor.DARK_GRAY + "]" + 
              ChatColor.GREEN + " spectators watching the game.");
          }
          ((Player)this.fire.get(event.getEntity())).sendMessage(this.prefix + ChatColor.DARK_AQUA + "You've gained " + ChatColor.DARK_GRAY + "[" + 
            ChatColor.GOLD + won + ChatColor.DARK_GRAY + "]" + ChatColor.DARK_AQUA + 
            " points for killing " + ChatColor.BLUE + event.getEntity().getName() + 
            ChatColor.DARK_GRAY + "!");
        }
        localObject = arena.ingame.iterator(); continue;player2 = (Player)((Iterator)localObject).next();
        player2.sendMessage(ChatColor.GOLD + "A cannon can be heard in the distance in memorial for " + 
          ChatColor.BLUE + event.getEntity().getName() + ChatColor.DARK_GRAY + ".");
      }
      manager.makeSpec((Player)event.getEntity());
      p.setHealth(20.0D);
      p.setFoodLevel(20);
      Player player2 = (localObject = p.getInventory().getContents()).length;
      for (Player localPlayer1 = 0; localPlayer1 < player2; localPlayer1++)
      {
        ItemStack i = localObject[localPlayer1];
        if (i != null)
        {
          p.getWorld().dropItemNaturally(p.getLocation(), i);
          p.getInventory().remove(i);
        }
      }
      if (p.getInventory().getHelmet() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getHelmet());
      }
      if (p.getInventory().getBoots() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getBoots());
      }
      if (p.getInventory().getLeggings() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getLeggings());
      }
      if (p.getInventory().getChestplate() != null) {
        p.getWorld().dropItemNaturally(p.getLocation(), p.getInventory().getChestplate());
      }
      p.getInventory().setHelmet(null);
      p.getInventory().setBoots(null);
      p.getInventory().setLeggings(null);
      p.getInventory().setChestplate(null);
      p.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
    }
  }
  
  @EventHandler
  public void damageRegister(EntityDamageByEntityEvent event)
  {
    if ((event.getDamager() instanceof Player))
    {
      if ((event.getEntity() instanceof Player)) {
        this.fire.put((Player)event.getEntity(), (Player)event.getDamager());
      }
    }
    else if (((event.getDamager() instanceof Arrow)) && 
      ((event.getEntity() instanceof Player)))
    {
      Arrow a = (Arrow)event.getDamager();
      this.fire.put((Player)event.getEntity(), (Player)a.getShooter());
    }
  }
  
  @EventHandler
  public void onInventory(InventoryInteractEvent event)
  {
    Player player = (Player)event.getWhoClicked();
    for (Arena a : this.arenas) {
      if (a.watching.contains(player)) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onIgnite(BlockIgniteEvent event)
  {
    for (final Arena arena : this.arenas) {
      if ((arena.getIngame().contains(event.getPlayer())) && 
        (event.getCause().equals(BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL)))
      {
        final Location loc = event.getBlock().getLocation();
        
        ItemStack flint = new ItemStack(Material.FLINT_AND_STEEL, 1, (short)(event.getPlayer().getItemInHand().getDurability() + 16));
        event.getPlayer().getInventory().setItem(event.getPlayer().getInventory().getHeldItemSlot(), flint);
        if (flint.getDurability() >= 63)
        {
          event.getPlayer().getItemInHand().setType(Material.AIR);
          event.getPlayer().getInventory().removeItem(new ItemStack[] { event.getPlayer().getItemInHand() });
        }
        new BukkitRunnable()
        {
          public void run()
          {
            if (arena.cleanup)
            {
              loc.getBlock().setType(Material.AIR);
              cancel();
            }
          }
        }.runTaskTimer(this, 20L, 20L);
      }
    }
  }
  
  @EventHandler
  public void onPlace(BlockPlaceEvent event)
  {
    for (Arena arena : this.arenas) {
      if (arena.watching.contains(event.getPlayer())) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onInteract(PlayerInteractEvent event)
  {
    for (Arena arena : this.arenas) {
      if (arena.watching.contains(event.getPlayer())) {
        event.setCancelled(true);
      }
    }
  }
  
  @EventHandler
  public void onBreak(BlockBreakEvent event)
  {
    if (!this.maintance.contains(event.getPlayer())) {
      for (final Arena arena : this.arenas) {
        if (arena.getIngame().contains(event.getPlayer()))
        {
          if ((event.getBlock().getType().equals(Material.LEAVES)) || 
            (event.getBlock().getType().equals(Material.LEAVES_2)) || 
            (event.getBlock().getType().equals(Material.VINE)) || 
            (event.getBlock().getType().equals(Material.RED_MUSHROOM)) || 
            (event.getBlock().getType().equals(Material.BROWN_MUSHROOM)) || 
            (event.getBlock().getType().equals(Material.LONG_GRASS)))
          {
            if (!event.getPlayer().getWorld().getName().equals("MCSGLobby"))
            {
              final BlockState state = event.getBlock().getState();
              Block b = event.getBlock();
              b.setType(Material.AIR);
              new BukkitRunnable()
              {
                public void run()
                {
                  if (arena.cleanup)
                  {
                    state.update(true, false);
                    cancel();
                  }
                }
              }.runTaskTimer(this, 20L, 20L);
            }
            else
            {
              event.setCancelled(true);
            }
          }
          else {
            event.setCancelled(true);
          }
        }
        else {
          event.setCancelled(true);
        }
      }
    }
  }
}
