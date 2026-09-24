package config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "customplayerspawn.json");

    public static SpawnConfig CONFIG = new SpawnConfig();

    public static void load(){
        if(CONFIG_FILE.exists()){
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                CONFIG = GSON.fromJson(reader, SpawnConfig.class);
            } catch (Exception e) {
                e.printStackTrace();

            }
        }else{
            save();
        }
    }

    public static void save(){
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(CONFIG, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
