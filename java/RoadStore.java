public class RoadStore {
    private NetworkRoad[] items = new NetworkRoad[16];
    private int size = 0;

    public void add(NetworkRoad road) {
        if (road == null) {
            return;
        }
        if (size == items.length) {
            NetworkRoad[] next = new NetworkRoad[items.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = items[i];
            }
            items = next;
        }
        items[size++] = road;
    }

    public boolean removeById(int roadId) {
        for (int i = 0; i < size; i++) {
            if (items[i] != null && items[i].roadId == roadId) {
                items[i] = items[--size];
                items[size] = null;
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    public NetworkRoad get(int index) {
        return items[index];
    }
}
