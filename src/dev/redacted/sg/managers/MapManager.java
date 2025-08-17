package dev.redacted.sg.managers;

import java.util.ArrayList;
import java.util.List;
import dev.redeacted.sg.Main;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

public class MapManager
{
  public String MAP_NAME = "Error: 1";
  public ArrayList<Location> spawns = new ArrayList();
  public boolean inUse = false;
  
  public MapManager(String map_name)
  {
    this.MAP_NAME = map_name;
    if (this.spawns != null) {
      loadSpawns();
    }
  }
  
  public void toggleUse()
  {
    this.inUse = (!this.inUse);
  }
  
  public boolean getInUse()
  {
    return this.inUse;
  }
  
  public ArrayList<Location> getSpawns()
  {
    loadSpawns();
    return this.spawns;
  }
  
  public Location getSpawn(int ID)
  {
    return (Location)this.spawns.get(ID);
  }
  
  public void loadSpawns()
  {
    List<Location> locations = Main.getInstance().getConfig().getList("arena." + this.MAP_NAME + ".locations.spawns");
    this.spawns.clear();
    this.spawns.addAll(locations);
  }
  
  public void addSpawn(Location location)
  {
    this.spawns.add(location);
    
    List<Location> locations = Main.getInstance().getConfig().getList("arena." + this.MAP_NAME + ".locations.spawns");
    if (locations != null)
    {
      locations.add(location);
    }
    else
    {
      locations = new ArrayList();
      locations.add(location);
    }
    Main.getInstance().getConfig().set("arena." + this.MAP_NAME + ".locations.spawns", locations);
    Main.getInstance().saveConfig();
    loadSpawns();
  }
  
  public void removeSpawn(int ID)
  {
    this.spawns.remove(ID);
  }
  
  public void clearSpawns()
  {
    this.spawns.clear();
  }
  
  public String getMapName()
  {
    return this.MAP_NAME;
  }
  
  public void setMapName(String map_name)
  {
    this.MAP_NAME = map_name;
  }
}
