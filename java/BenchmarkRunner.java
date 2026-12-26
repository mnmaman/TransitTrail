import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class BenchmarkRunner {
    private static final int[] SIZES = {100, 1000, 10000, 50000};
    private static final int AVG_DEGREE = 4;
    private static final int RUNS = 10;

    public static void main(String[] args) throws IOException {
        DijkstraSolver solver = new DijkstraSolver();
        Random rng = new Random(27);

        StringBuilder csv = new StringBuilder();
        csv.append("V,E,avg_time_ms,v_plus_e_log2_v\n");

        System.out.printf("%-8s %-10s %-14s %-18s%n", "V", "E_dir", "AvgTime(ms)", "(V+E)*log2(V)");
        for (int v : SIZES) {
            int edgesPerVertex = Math.min(AVG_DEGREE, Math.max(1, v - 1));
            BusGraph graph = generateRandomGraph(v, edgesPerVertex, rng);
            int directedEdges = countDirectedEdges(graph, v);

            // Warmup run (excluded from average)
            solver.solve(graph, 0, v - 1, DijkstraSolver.MODE_TIME);

            long totalNs = 0;
            for (int r = 0; r < RUNS; r++) {
                long start = System.nanoTime();
                solver.solve(graph, 0, v - 1, DijkstraSolver.MODE_TIME);
                long end = System.nanoTime();
                totalNs += (end - start);
            }

            double avgMs = (totalNs / (double) RUNS) / 1_000_000.0;
            double logV = Math.log(Math.max(2, v)) / Math.log(2.0);
            double expected = (v + directedEdges) * logV;

            System.out.printf("%-8d %-10d %-14.3f %-18.1f%n", v, directedEdges, avgMs, expected);
            csv.append(v).append(',').append(directedEdges).append(',')
               .append(String.format("%.4f", avgMs)).append(',')
               .append(String.format("%.1f", expected)).append('\n');
        }

        try (PrintWriter out = new PrintWriter(new FileWriter("benchmark_results.csv"))) {
            out.print(csv.toString());
        }
        System.out.println("\nSaved benchmark_results.csv");
    }

    private static BusGraph generateRandomGraph(int v, int edgesPerVertex, Random rng) {
        BusGraph graph = new BusGraph(v);
        int nextRoadId = 1;

        // Spanning chain so the graph is connected
        for (int i = 1; i < v; i++) {
            int u = rng.nextInt(i);
            addRoadPair(graph, nextRoadId++, u, i, 100 + (nextRoadId % 30),
                    5 + rng.nextInt(40), 20 + rng.nextInt(120));
        }

        // Extra random roads
        for (int u = 0; u < v; u++) {
            for (int k = 0; k < edgesPerVertex; k++) {
                int w = rng.nextInt(v);
                if (w == u) continue;
                addRoadPair(graph, nextRoadId++, u, w, 100 + (nextRoadId % 30),
                        5 + rng.nextInt(40), 20 + rng.nextInt(120));
            }
        }
        return graph;
    }

    private static void addRoadPair(BusGraph graph, int roadId, int u, int w,
                                    int routeNo, int timeMin, int fareRs) {
        NetworkRoad forward = new NetworkRoad(roadId, u, w, routeNo, timeMin, timeMin, fareRs);
        NetworkRoad backward = new NetworkRoad(roadId, w, u, routeNo, timeMin, timeMin, fareRs);
        graph.addRoad(forward);
        graph.addRoad(backward);
    }

    private static int countDirectedEdges(BusGraph graph, int v) {
        int count = 0;
        for (int u = 0; u < v; u++) {
            for (Edge e = graph.getNeighbors(u); e != null; e = e.next) {
                count++;
            }
        }
        return count;
    }
}
