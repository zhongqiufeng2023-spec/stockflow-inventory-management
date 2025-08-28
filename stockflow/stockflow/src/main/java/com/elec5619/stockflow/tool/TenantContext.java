package com.elec5619.stockflow.tool;

public final class TenantContext {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();
    public static void set(String tenant) { CURRENT.set(tenant); }
    public static String get() { return CURRENT.get(); } // 允许空，后面 resolver 给默认
    public static void clear() { CURRENT.remove(); }
}
