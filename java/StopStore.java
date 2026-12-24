public class StopStore {
    private Stop[] items = new Stop[16];
    private int size = 0;
    private int maxId = 0;

    public void add(Stop stop) {
        if (stop == null) {
            return;
        }
        if (size == items.length) {
            Stop[] next = new Stop[items.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = items[i];
            }
            items = next;
        }
        items[size++] = stop;
        if (stop.id > maxId) {
            maxId = stop.id;
        }
    }

    public Stop getById(int id) {
        for (int i = 0; i < size; i++) {
            if (items[i] != null && items[i].id == id) {
                return items[i];
            }
        }
        return null;
    }

    public boolean removeById(int id) {
        for (int i = 0; i < size; i++) {
            if (items[i] != null && items[i].id == id) {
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

    public int maxId() {
        return maxId;
    }

    public Stop get(int index) {
        return items[index];
    }
}
