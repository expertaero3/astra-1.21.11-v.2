package dev.astra;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Config {
    public static Config get = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("astra.json");
    public static final int[] THEMES = {0xFF3DB8FF, 0xFF8A7CFF, 0xFF4CE0A0, 0xFFFF6B8A, 0xFFFFC857, 0xFFFFFFFF};
    public static final String[] THEME_NAMES = {"Голубой", "Фиолетовый", "Мятный", "Розовый", "Жёлтый", "Белый", "Радуга"};

    public Set<String> enabled = new HashSet<>(Arrays.asList("watermark", "fps", "coords", "keys", "discord"));
    public Map<String, int[]> pos = new HashMap<>();
    public String nick = "", lastName = "", autoCmd = "";
    public String discordAppId = "1584639224760504333";
    public int theme = 0, grid = 8, crosshair = 0, cps = 8, cmdSeconds = 60;
    public boolean snap = true;

    public static boolean on(String id) { return get.enabled.contains(id); }

    public static int accent() {
        if (get.theme >= THEMES.length) return 0xFF000000 | java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.55f, 1f);
        return THEMES[get.theme];
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) {
                    get = c;
                    if (get.discordAppId == null || get.discordAppId.isBlank()) get.discordAppId = "1584639224760504333";
                    if (get.grid < 2) get.grid = 8;
                    if (get.cps < 1 || get.cps > 15) get.cps = 8;
                    if (get.cmdSeconds < 10) get.cmdSeconds = 60;
                }
            }
        } catch (Exception e) { System.err.println("[ASTRA] config: " + e); }
    }

    public static void save() {
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(get)); }
        catch (Exception e) { System.err.println("[ASTRA] config: " + e); }
    }
}
