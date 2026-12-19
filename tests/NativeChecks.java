package amit.keyboard;
public final class NativeChecks {
    public static void main(String[] args) { compare(true); }
    public static void run() { compare(false); }
    private static void compare(boolean export) {
        java.util.Random rng=new java.util.Random(24);
        for(int i=0;i<25000;i++) {
            StringBuilder input=new StringBuilder();
            int n=i<17576?3:1+rng.nextInt(48);
            int code=i;
            while(n-->0){
                input.append(i<17576?(char)('a'+code%26):"abcdefghijklmnopqrstuvwxyz0123456789".charAt(rng.nextInt(36)));
                code/=26;
            }
            String s=input.toString();
            if(export) System.out.println(s+" "+Engine.basicJava(s));
            else if(!Engine.basicJava(s).equals(NativeEngine.basic(s))) throw new AssertionError("conversion "+i);
        }
    }
}
