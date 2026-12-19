package amit.keyboard;

final class NativeEngine {
    private static boolean available = load();

    private static boolean load() {
        if (!"Dalvik".equals(System.getProperty("java.vm.name"))) return false;
        try { System.loadLibrary("amit"); return true; }
        catch (UnsatisfiedLinkError | SecurityException ignored) { return false; }
    }

    static String basic(String text) {
        if (available) {
            try { return convert(text); }
            catch (UnsatisfiedLinkError ignored) { available=false; }
        }
        return null;
    }
    private static native String convert(String text);
}
