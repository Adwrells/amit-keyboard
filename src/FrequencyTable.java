package amit.keyboard;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.TreeMap;

final class FrequencyTable {
    final TreeMap<String,Integer> rows=new TreeMap<>();

    private static String hash(String word) throws GeneralSecurityException {
        byte[] bytes=word.getBytes(StandardCharsets.UTF_8);
        return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    int count(String word) throws GeneralSecurityException {
        return rows.isEmpty()?0:rows.getOrDefault(hash(word),0);
    }

    void increment(String word) throws GeneralSecurityException {
        String id=hash(word);
        rows.put(id,Math.min(127,rows.getOrDefault(id,0)+1));
    }
}
