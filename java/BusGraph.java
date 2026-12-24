public class BusGraph {
    private Edge[] adj;

    public BusGraph(int initialCapacity) {
        this.adj = new Edge[Math.max(1, initialCapacity + 1)];
    }

    private void ensureCapacity(int stopId) {
        if (stopId < adj.length) {
            return;
        }
        int newSize = adj.length;
        while (newSize <= stopId) {
            newSize *= 2;
        }
        Edge[] next = new Edge[newSize];
        for (int i = 0; i < adj.length; i++) {
            next[i] = adj[i];
        }
        adj = next;
    }

    public void addRoad(NetworkRoad road) {
        if (road == null || road.closed) {
            return;
        }
        ensureCapacity(road.stopA);
        ensureCapacity(road.stopB);

        adj[road.stopA] = new Edge(road.stopB, road.routeNo, road.adjustedTimeMin, road.fareRs, adj[road.stopA]);
        adj[road.stopB] = new Edge(road.stopA, road.routeNo, road.adjustedTimeMin, road.fareRs, adj[road.stopB]);
    }

    public Edge getNeighbors(int stopId) {
        if (stopId < 0 || stopId >= adj.length) {
            return null;
        }
        return adj[stopId];
    }

    public int capacity() {
        return adj.length;
    }
}
