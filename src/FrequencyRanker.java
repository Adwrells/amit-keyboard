package amit.keyboard;

final class FrequencyRanker {
    private java.util.Map<String,Integer> ids;
    private byte[] counts;
    private static final class Vocabulary {
        static final java.util.Map<String,Integer> ids=new java.util.HashMap<>();
        static {
            for (String[] row : Engine.vocabulary())
                for (int i=1; i<row.length; i++) ids.putIfAbsent(row[i], ids.size());
            // Only explicitly approved syllable outputs can become counters.
            for (String reading : new String[]{"बताउ","बनाउ","सिकाउ","देखाउ","सुनाउ","बोलाउ"})
                ids.putIfAbsent(reading, ids.size());
        }
    }

    static byte[] snapshot(FrequencyTable table) throws java.security.GeneralSecurityException {
        byte[] result=new byte[Vocabulary.ids.size()];
        for (java.util.Map.Entry<String,Integer> item : Vocabulary.ids.entrySet())
            result[item.getValue()]=(byte)table.count(item.getKey());
        return result;
    }

    int vocabularySize() { return counts == null ? 0 : counts.length; }
    int count(int id) { return counts[id]; }
    void restore(int id, int value) {
        if (id<0 || id>=vocabularySize()) return;
        counts[id] = (byte)Math.max(0, Math.min(127, value));

    }

    void personalize(boolean enabled) {

        if (!enabled) {
            ids = null;
            counts = null;
        } else if (ids == null) {
            ids = Vocabulary.ids;
            counts = new byte[ids.size()];
        }
    }

    int learn(String reading) {
        Integer id = ids == null ? null : ids.get(reading);
        if (id == null) return -1;
        if (counts[id] < 127) counts[id]++;

        return id;
    }

    String knownWord(int id) {
        for (java.util.Map.Entry<String,Integer> item : Vocabulary.ids.entrySet())
            if(item.getValue()==id) return item.getKey();
        throw new IllegalArgumentException();
    }

    int score(String value) {
        if (!enabled()) return 0;
        Integer id = ids.get(value);
        return id == null ? 0 : counts[id];
    }
    boolean enabled() { return counts != null; }
}
