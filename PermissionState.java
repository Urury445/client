package gg.keffzye.client;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class PermissionState {
    private static final Set<String> ALLOWED = ConcurrentHashMap.newKeySet();
    private static volatile boolean synced;
    private PermissionState() {}

    public static boolean allowed(String id) { return synced && ALLOWED.contains(id); }
    public static void set(String id, boolean allowed) {
        if (allowed) ALLOWED.add(id); else ALLOWED.remove(id);
        synced = true;
        if (!allowed) ModuleRegistry.disable(id);
    }
    public static void clear() { ALLOWED.clear(); synced = false; ModuleRegistry.disableAll(); }
    public static boolean synced() { return synced; }
}
