import java.util.Arrays;

public class MinHeap {
    private int[] stops = new int[32];
    private int[] costs = new int[32];
    private int[] pos = new int[64];
    private int size;

    public MinHeap() {
        Arrays.fill(pos, -1);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void insert(int stopId, int cost) {
        ensurePos(stopId);
        if (pos[stopId] != -1) {
            decreaseKey(stopId, cost);
            return;
        }
        if (size == stops.length) {
            stops = Arrays.copyOf(stops, stops.length * 2);
            costs = Arrays.copyOf(costs, costs.length * 2);
        }
        int i = size++;
        set(i, stopId, cost);
        siftUp(i);
    }

    public int extractMin() {
        if (size == 0) {
            return -1;
        }
        int minStop = stops[0];
        pos[minStop] = -1;
        if (--size > 0) {
            set(0, stops[size], costs[size]);
            siftDown(0);
        }
        return minStop;
    }

    public void decreaseKey(int stopId, int newCost) {
        ensurePos(stopId);
        int i = pos[stopId];
        if (i == -1) {
            insert(stopId, newCost);
        } else if (newCost < costs[i]) {
            costs[i] = newCost;
            siftUp(i);
        }
    }

    private void siftUp(int i) {
        int s = stops[i], c = costs[i];
        while (i > 0) {
            int p = (i - 1) / 2;
            if (costs[p] <= c) {
                break;
            }
            set(i, stops[p], costs[p]);
            i = p;
        }
        set(i, s, c);
    }

    private void siftDown(int i) {
        int s = stops[i], c = costs[i];
        while (true) {
            int l = i * 2 + 1, r = l + 1;
            if (l >= size) {
                break;
            }
            int min = (r < size && costs[r] < costs[l]) ? r : l;
            if (c <= costs[min]) {
                break;
            }
            set(i, stops[min], costs[min]);
            i = min;
        }
        set(i, s, c);
    }

    private void set(int i, int stopId, int cost) {
        stops[i] = stopId;
        costs[i] = cost;
        pos[stopId] = i;
    }

    private void ensurePos(int stopId) {
        if (stopId < pos.length) {
            return;
        }
        int oldLen = pos.length;
        int newLen = oldLen;
        while (newLen <= stopId) {
            newLen *= 2;
        }
        pos = Arrays.copyOf(pos, newLen);
        Arrays.fill(pos, oldLen, newLen, -1);
    }
}
