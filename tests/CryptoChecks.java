package amit.keyboard;

import javax.crypto.*;
import java.security.GeneralSecurityException;
import java.nio.charset.StandardCharsets;

final class CryptoChecks {
    interface Attempt { void run() throws Exception; }
    static int total;
    static void check(boolean valid) {
        if(!valid) throw new AssertionError("check "+total);
        total++;
    }
    static void reject(Attempt attempt) throws Exception {
        try { attempt.run(); }
        catch(GeneralSecurityException expected) { total++; return; }
        throw new AssertionError("unsafe input accepted at "+total);
    }

    public static void main(String[] args) throws Exception {
        KeyGenerator g=KeyGenerator.getInstance("AES");
        g.init(256);
        SecretKey key=g.generateKey();
        FrequencyTable table=new FrequencyTable();
        table.increment("नेपाली");
        table.increment("नेपाली");
        FrequencyCsv codec=new FrequencyCsv();
        String csv=new String(codec.encode(table),StandardCharsets.UTF_8);
        check(!csv.contains("नेपाली") && csv.endsWith(",2\n"));
        FeatureBucket<FrequencyTable> bucket=new FeatureBucket<>("suggestions",codec);
        FeatureBucket<FrequencyTable> other=new FeatureBucket<>("other",codec);
        byte[] a=bucket.seal(key,table), b=bucket.seal(key,table);
        check(!java.util.Arrays.equals(a,b));
        check(bucket.open(key,a).count("नेपाली")==2);
        reject(()->other.open(key,a));
        reject(()->bucket.open(g.generateKey(),a));
        reject(()->bucket.open(key,new byte[16]));
        reject(()->bucket.open(key,new byte[1000000]));
        a[a.length-1]^=1;
        reject(()->bucket.open(key,a));
        String row=csv.substring(csv.indexOf('\n')+1);
        for(String bad:new String[]{csv+row, csv.replace(",2",",128"),csv.replace(",2",",-1"),
                csv.replace(",2",",0"),csv.replace(",2",",2,3"),"bad",csv+"private,1\n",csv.trim()})
            reject(()->codec.decode(bad.getBytes(StandardCharsets.UTF_8)));
        for(int i=0;i<200;i++) table.increment("नेपाली");
        check(table.count("नेपाली")==127);
        System.out.println(total+" storage guardrails passed");
    }
}
