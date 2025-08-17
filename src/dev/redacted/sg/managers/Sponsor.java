package dev.redacted.sg.managers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import dev.redeacted.sg.Main;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

public class Sponsor
  implements Listener
{
  public static HashMap<ItemStack, Integer> items = new HashMap();
  public static Inventory inv = Bukkit.createInventory(null, 9, ChatColor.GREEN + "Choose an item");
  public static HashMap<Player, Player> players = new HashMap();
  
  public static void openMenu(Player player)
  {
    inv.clear();
    for (ItemStack item : items.keySet())
    {
      ItemStack stack = item;
      ItemMeta meta = stack.getItemMeta();
      meta.setDisplayName(ChatColor.LIGHT_PURPLE + WordUtils.capitalizeFully(item.getType().toString().replaceAll("_", " ").toLowerCase()));
      ArrayList<String> lore = new ArrayList();
      lore.add(ChatColor.GRAY + items.get(item) + " points");
      meta.setLore(lore);
      stack.setItemMeta(meta);
      inv.addItem(new ItemStack[] { item });
    }
    player.openInventory(inv);
  }
  
  @EventHandler
  public void onInteract(InventoryClickEvent event)
  {
    if (event.getInventory().getTitle().equals(inv.getTitle()))
    {
      event.setCancelled(true);
      List<String> lores = event.getCurrentItem().getItemMeta().getLore();
      String lore = (String)lores.get(0);
      int i = Integer.parseInt(ChatColor.stripColor(lore.replaceAll(" points", "")));
      PointManager manager = new PointManager();
      if (manager.getPoints((Player)event.getWhoClicked()) >= i)
      {
        manager.takePoints((Player)event.getWhoClicked(), i);
        Player giveitems = (Player)players.get(event.getWhoClicked());
        ItemStack item = event.getCurrentItem();
        item.setAmount(event.getCurrentItem().getAmount());
        ItemMeta meta = new ItemStack(Material.STONE).getItemMeta();
        item.setItemMeta(meta);
        giveitems.getInventory().addItem(new ItemStack[] { item });
        giveitems.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + " Suprise - you were sponsored by " + ChatColor.GREEN + event.getWhoClicked().getName() + ChatColor.WHITE + "!");
        giveitems.sendMessage(Main.getInstance().prefix + ChatColor.WHITE + "Remember to thank them!");
      }
    }
  }
}
