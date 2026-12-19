package amit.keyboard;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import java.security.GeneralSecurityException;
import java.io.IOException;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

// One worker serializes all Keystore calls. Never queue editor text.
final class Feedback {
    static final FeatureBucket<FrequencyTable> BUCKET=new FeatureBucket<>("suggestions",new FrequencyCsv());
    private static final String ALIAS=BUCKET.name+".v1";
    private static final ExecutorService worker=Executors.newSingleThreadExecutor();
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static volatile int generation;
    private static FrequencyTable table;

    private static KeyStore store() throws GeneralSecurityException,IOException {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        return ks;
    }

    private static SecretKey key(boolean create) throws GeneralSecurityException,IOException {
        SecretKey k=(SecretKey)store().getKey(ALIAS,null);
        if(k!=null) return k;
        if(!create) throw new GeneralSecurityException();
        KeyGenerator generator=KeyGenerator.getInstance("AES","AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build());
        return generator.generateKey();
    }

    static void reset(SharedPreferences prefs,boolean enabled) {
        generation++;
        prefs.edit().clear().putBoolean("enabled",enabled).apply();
        worker.execute(()->{
            table=null;
            try { store().deleteEntry(ALIAS); }
            catch(GeneralSecurityException|IOException|RuntimeException ignored) {
                // The encrypted payload has already been removed.
            }
        });
    }

    static void process(SharedPreferences prefs,String knownWord, java.util.function.Consumer<byte[]> ready) {
        int revision=generation;
        worker.execute(()->{
            if(revision!=generation) return;
            try {
                if(table==null) {
                    String saved=prefs.getString("sealed",null);
                    if(saved!=null && saved.length()>87420) throw new GeneralSecurityException();
                    table=saved==null ? new FrequencyTable() :
                        BUCKET.open(key(false),Base64.getDecoder().decode(saved));
                }
                if(knownWord!=null) {
                    table.increment(knownWord);
                    String encrypted=Base64.getEncoder().encodeToString(BUCKET.seal(key(true),table));
                    main.post(()->{
                        if(revision==generation) prefs.edit().putString("sealed",encrypted).apply();
                    });
                }
                if(ready!=null) {
                    byte[] snapshot=FrequencyRanker.snapshot(table);
                    main.post(()->{
                        if(revision==generation) ready.accept(snapshot);
                    });
                }
            } catch(GeneralSecurityException|IOException|RuntimeException failure) {
                table=null;
                // Do not write plaintext or log input if private storage fails.
            }
        });
    }
}
