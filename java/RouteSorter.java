public class RouteSorter {
    public static class Entry {
        public final int stopId;
        public final int cost;

        public Entry(int stopId, int cost) {
            this.stopId = stopId;
            this.cost = cost;
        }
    }

    public void sortByCost(Entry[] items, int n) {
        if (n <= 1)
            return;
        mergeSort(items, new Entry[n], 0, n - 1);
    }

    private void mergeSort(Entry[] items, Entry[] temp, int left, int right) {
        if (left >= right)
            return;
        int mid = (left + right) / 2;
        mergeSort(items, temp, left, mid);
        mergeSort(items, temp, mid + 1, right);
        merge(items, temp, left, mid, right);
    }

    private void merge(Entry[] items, Entry[] temp, int left, int mid, int right) {
        int i = left, j = mid + 1, k = left;
        while (i <= mid && j <= right) {
            temp[k++] = (items[i].cost <= items[j].cost) ? items[i++] : items[j++];
        }
        while (i <= mid)
            temp[k++] = items[i++];
        while (j <= right)
            temp[k++] = items[j++];
        for (int idx = left; idx <= right; idx++)
            items[idx] = temp[idx];
    }
}
