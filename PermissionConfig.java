package gg.keffzye.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

public final class PermissionConfig {
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("keffzye-permissions.json");
    private static Map<String,Set<String>> grants=new HashMap<>();
    private PermissionConfig(){}

    public static synchronized void load() {
        try {
            if(Files.exists(FILE)) {
                Type type=new TypeToken<Map<String,Set<String>>>(){}.getType();
                Map<String,Set<String>> loaded=GSON.fromJson(Files.readString(FILE),type);
                if(loaded!=null) grants=loaded;
            } else {
                grants.put("default",Set.of("killaura","reach","velocity","esp","xray","player_highlight","fly","speed","nofall","hitbox","fullbright","coordinates"));
                save();
            }
        } catch(Exception e) {
            System.err.println("[Keffzye] Permission config error: "+e.getMessage());
        }
    }

    public static synchronized boolean allowed(ServerPlayer player,String module) {
        return grants.getOrDefault("default",Set.of()).contains(module)
            || grants.getOrDefault(player.getUUID().toString(),Set.of()).contains(module);
    }

    public static synchronized Set<String> allModuleIds() {
        return Set.of("killaura","reach","velocity","esp","xray","player_highlight","fly","speed","nofall","hitbox","fullbright","coordinates");
    }

    public static synchronized Set<String> permissionsFor(ServerPlayer player) {
        Set<String> out=new HashSet<>(grants.getOrDefault("default",Set.of()));
        out.addAll(grants.getOrDefault(player.getUUID().toString(),Set.of()));
        return out;
    }

    private static void save() throws Exception {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE,GSON.toJson(grants),StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);
    }
}
