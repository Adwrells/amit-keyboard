package amit.keyboard;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

// Strict two-column format. Never export real user preferences as plaintext.
final class FrequencyCsv implements FeatureBucket.Codec<FrequencyTable> {
    private static final String HEADER="word_sha256_base64,count\n";
    public String version() { return "csv-v1"; }

    public byte[] encode(FrequencyTable table) throws GeneralSecurityException {
        if(table.rows.size()>1024) throw new GeneralSecurityException();
        StringBuilder data=new StringBuilder(HEADER);
        table.rows.forEach((id,n)->data.append(id).append(',').append(n).append('\n'));
        return data.toString().getBytes(StandardCharsets.UTF_8);
    }

    public FrequencyTable decode(byte[] bytes) throws GeneralSecurityException {
        String data=new String(bytes,StandardCharsets.UTF_8);
        if(!data.startsWith(HEADER)||!data.endsWith("\n")) throw new GeneralSecurityException();
        FrequencyTable result=new FrequencyTable();
        int start=HEADER.length();
        while(start<data.length()) {
            int end=data.indexOf('\n',start);
            if(end-start<46 || end-start>48 || data.charAt(start+44)!=',' ||
                    result.rows.size()>=1024) throw new GeneralSecurityException();
            String id=data.substring(start,start+44);
            try {
                byte[] hash=Base64.getDecoder().decode(id);
                if(hash.length!=32 || !Base64.getEncoder().encodeToString(hash).equals(id))
                    throw new GeneralSecurityException();
                String field=data.substring(start+45,end);
                int count=Integer.parseInt(field);
                if(count<1 || count>127 || !Integer.toString(count).equals(field) ||
                        result.rows.put(id,count)!=null) throw new GeneralSecurityException();
            } catch(IllegalArgumentException bad) { throw new GeneralSecurityException(); }
            start=end+1;
        }
        return result;
    }
}
