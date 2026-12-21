package gg.keffzye.client;

import java.util.*;

public final class ModuleRegistry {
    private static final Map<String, FeatureModule> MODULES = new LinkedHashMap<>();
    private ModuleRegistry() {}

    public static void init() {
        if (!MODULES.isEmpty()) return;
        add("killaura","Combat"); add("reach","Combat"); add("velocity","Combat");
        add("esp","Render"); add("xray","Render"); add("player_highlight","Render");
        add("fly","Movement"); add("speed","Movement"); add("nofall","Movement");
        add("hitbox","Player"); add("fullbright","Render"); add("coordinates","HUD");
    }
    private static void add(String id,String category) { MODULES.put(id,new FeatureModule(id,category)); }
    public static Collection<FeatureModule> all() { return Collections.unmodifiableCollection(MODULES.values()); }
    public static FeatureModule get(String id) { return MODULES.get(id); }
    public static boolean enabled(String id) { FeatureModule m=MODULES.get(id); return m!=null&&m.enabled(); }
    public static void disable(String id) { FeatureModule m=MODULES.get(id); if(m!=null)m.setLocal(false); }
    public static void disableAll() { MODULES.values().forEach(m->m.setLocal(false)); }
}
