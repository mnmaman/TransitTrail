import java.util.Arrays;

public class DijkstraSolver {
    public static final int INF = Integer.MAX_VALUE / 4;
    public static final int MODE_TIME = 0;
    public static final int MODE_FARE = 1;

    public static class Result {
        public final int[] dist;
        public final int[] prevStop;
        public final int[] prevRoute;

        public Result(int[] dist, int[] prevStop, int[] prevRoute) {
            this.dist = dist;
            this.prevStop = prevStop;
            this.prevRoute = prevRoute;
        }
    }

    public Result solve(BusGraph graph, int start, int maxStopId, int mode) {
        int n = Math.max(graph.capacity(), maxStopId + 1);
        int[] dist = new int[n];
        int[] prevStop = new int[n];
        int[] prevRoute = new int[n];
        boolean[] done = new boolean[n];

        Arrays.fill(dist, INF);
        Arrays.fill(prevStop, -1);
        Arrays.fill(prevRoute, -1);

        MinHeap heap = new MinHeap();
        dist[start] = 0;
        heap.insert(start, 0);

        while (!heap.isEmpty()) {
            int u = heap.extractMin();
            if (u < 0 || u >= n || done[u])
                continue;
            done[u] = true;

            for (Edge e = graph.getNeighbors(u); e != null; e = e.next) {
                int v = e.toStop;
                if (v < 0 || v >= n || done[v])
                    continue;

                int cost = (mode == MODE_FARE) ? e.fareRs : e.timeMin;
                int nextCost = dist[u] + cost;
                if (nextCost < dist[v]) {
                    dist[v] = nextCost;
                    prevStop[v] = u;
                    prevRoute[v] = e.routeNo;
                    heap.decreaseKey(v, nextCost);
                }
            }
        }
        return new Result(dist, prevStop, prevRoute);
    }

    public int[] reconstructPath(Result res, int start, int end) {
        if (end < 0 || end >= res.dist.length || res.dist[end] >= INF)
            return new int[0];

        int[] temp = new int[res.dist.length];
        int len = 0;
        for (int cur = end; cur != -1 && len < temp.length; cur = res.prevStop[cur]) {
            temp[len++] = cur;
            if (cur == start)
                break;
        }
        if (len == 0 || temp[len - 1] != start)
            return new int[0];

        int[] path = new int[len];
        for (int i = 0; i < len; i++)
            path[i] = temp[len - 1 - i];
        return path;
    }
}
