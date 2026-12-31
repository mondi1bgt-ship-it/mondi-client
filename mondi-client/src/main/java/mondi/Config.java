package mondi;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public boolean tracers = true, nametags = true, esp = true;
    public boolean players = true, mobs = false, animals = false;
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("mondi.json"); }
    static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(file()), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) { return new Config(); }
    }
    void save() {
        try { Files.writeString(file(), new Gson().toJson(this)); } catch (Exception ignored) {}
    }
}
