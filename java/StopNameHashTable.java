public class StopNameHashTable {
    private static class Entry {
        final String key;
        int stopId;
        Entry next;

        Entry(String key, int stopId, Entry next) {
            this.key = key;
            this.stopId = stopId;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int size;

    public StopNameHashTable() {
        this(64);
    }

    public StopNameHashTable(int initialCapacity) {
        int cap = 16;
        while (cap < initialCapacity) {
            cap *= 2;
        }
        this.buckets = new Entry[cap];
    }

    private int hashIndex(String name, int length) {
        String normalized = normalize(name);
        long hash = 7;
        for (int i = 0; i < normalized.length(); i++) {
            hash = hash * 31 + normalized.charAt(i);
        }
        long mixed = hash ^ (hash >>> 16);
        int idx = (int) (mixed % length);
        return idx < 0 ? idx + length : idx;
    }

    private String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }

    public void put(String stopName, int stopId) {
        if (stopName == null || stopName.trim().isEmpty()) {
            return;
        }
        if ((double) (size + 1) / buckets.length > 0.75) {
            resize();
        }
        String key = normalize(stopName);
        int idx = hashIndex(key, buckets.length);

        Entry curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equals(key)) {
                curr.stopId = stopId;
                return;
            }
            curr = curr.next;
        }

        buckets[idx] = new Entry(key, stopId, buckets[idx]);
        size++;
    }

    public int get(String stopName) {
        String key = normalize(stopName);
        int idx = hashIndex(key, buckets.length);
        Entry curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equals(key)) {
                return curr.stopId;
            }
            curr = curr.next;
        }
        return -1;
    }

    public boolean contains(String stopName) {
        return get(stopName) != -1;
    }

    public boolean remove(String stopName) {
        String key = normalize(stopName);
        int idx = hashIndex(key, buckets.length);
        Entry curr = buckets[idx];
        Entry prev = null;

        while (curr != null) {
            if (curr.key.equals(key)) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    private void resize() {
        Entry[] nextBuckets = new Entry[buckets.length * 2];
        for (int i = 0; i < buckets.length; i++) {
            Entry curr = buckets[i];
            while (curr != null) {
                Entry next = curr.next;
                int idx = hashIndex(curr.key, nextBuckets.length);
                curr.next = nextBuckets[idx];
                nextBuckets[idx] = curr;
                curr = next;
            }
        }
        buckets = nextBuckets;
    }

    public int size() {
        return size;
    }
}
