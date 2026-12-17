package amit.keyboard;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Storage boundary. A feature owns one namespace and one versioned codec. */
final class FeatureBucket<T> {
    interface Codec<T> {
        String version();
        byte[] encode(T data) throws GeneralSecurityException;
        T decode(byte[] data) throws GeneralSecurityException;
    }

    private static final int LIMIT=65536;
    private static final String CIPHER="AES/GCM/NoPadding";
    final String name;
    private final byte[] domain;
    private final Codec<T> codec;

    FeatureBucket(String name, Codec<T> codec) {
        if(!name.matches("[a-z][a-z0-9_]{0,31}")) throw new IllegalArgumentException();
        this.name="amit."+name;
        this.codec=codec;
        domain=(this.name+"/"+codec.version()).getBytes(StandardCharsets.UTF_8);
    }

    byte[] seal(SecretKey key,T data) throws GeneralSecurityException {
        byte[] plain=codec.encode(data);
        if(plain.length>LIMIT) throw new GeneralSecurityException();
        Cipher c=Cipher.getInstance(CIPHER);
        c.init(Cipher.ENCRYPT_MODE,key);
        c.updateAAD(domain);
        byte[] iv=c.getIV();
        if(iv.length!=12) throw new GeneralSecurityException();
        byte[] payload=c.doFinal(plain);
        byte[] blob=Arrays.copyOf(iv,12+payload.length);
        System.arraycopy(payload,0,blob,12,payload.length);
        return blob;
    }

    T open(SecretKey key,byte[] blob) throws GeneralSecurityException {
        if(blob.length<28 || blob.length>LIMIT+28) throw new GeneralSecurityException();
        Cipher c=Cipher.getInstance(CIPHER);
        c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,blob,0,12));
        c.updateAAD(domain);
        return codec.decode(c.doFinal(blob,12,blob.length-12));
    }
}
