package xox.labvorty.jarred_delight;

public final class JarredDelightMod {
    public static final String MOD_ID = "jarred_delight";
    private static JarredDelightPlatform platform;

    public static void init(JarredDelightPlatform p) {
        platform = p;
    }

    public static JarredDelightPlatform getPlatform() {
        return platform;
    }
}
