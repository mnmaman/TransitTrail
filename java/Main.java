import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter R (last two digits of registration number): ");
        int r = scanner.nextInt();
        scanner.nextLine();

        NetworkConfig config = new NetworkConfig(r);
        StopStore stops = new StopStore();
        RoadStore roads = new RoadStore();
        StopNameHashTable nameTable = new StopNameHashTable();

        CsvLoader loader = new CsvLoader();
        int stopCount = loader.loadStops("stops.csv", stops);
        int roadCount = loader.loadRoads("roads.csv", roads, config);

        BusGraph graph = new BusGraph(stops.maxId());
        for (int i = 0; i < stops.size(); i++) {
            Stop s = stops.get(i);
            nameTable.put(s.name, s.id);
        }
        for (int i = 0; i < roads.size(); i++) {
            graph.addRoad(roads.get(i));
        }

        Stop home = stops.getById(config.homeStopId);
        System.out.println("R = " + config.R);
        System.out.println("Home Stop: " + config.homeStopId + " - " + (home != null ? home.name : "Unknown"));
        System.out.println("Stops loaded: " + stopCount + ", Roads read: " + roadCount);

        System.out.println("\n--- CLOSED ROADS ---");
        int closedCount = 0;
        for (int i = 0; i < roads.size(); i++) {
            NetworkRoad road = roads.get(i);
            if (road.closed) {
                closedCount++;
                System.out.printf("Road %d: %s (%d) <-> %s (%d) | Route %d | %d min | Rs %d%n",
                        road.roadId, stopName(stops, road.stopA), road.stopA,
                        stopName(stops, road.stopB), road.stopB, road.routeNo, road.timeMin, road.fareRs);
            }
        }
        System.out.println("Total closed: " + closedCount);

        System.out.println("\n--- CONGESTED OPEN ROADS ---");
        int congestedCount = 0;
        for (int i = 0; i < roads.size(); i++) {
            NetworkRoad road = roads.get(i);
            if (!road.closed && road.congested) {
                congestedCount++;
                System.out.printf("Road %d: %s (%d) <-> %s (%d) | Route %d | %d -> %d min | Rs %d%n",
                        road.roadId, stopName(stops, road.stopA), road.stopA,
                        stopName(stops, road.stopB), road.stopB, road.routeNo,
                        road.timeMin, road.adjustedTimeMin, road.fareRs);
            }
        }
        System.out.println("Total congested: " + congestedCount);

        DijkstraSolver solver = new DijkstraSolver();
        DijkstraSolver.Result timeRes = solver.solve(graph, config.homeStopId, stops.maxId(), DijkstraSolver.MODE_TIME);

        System.out.print("\nEnter destination stop name (or press Enter to skip): ");
        String destName = scanner.nextLine().trim();
        if (!destName.isEmpty()) {
            int destId = nameTable.get(destName);
            if (destId == -1) {
                System.out.println("Stop not found: " + destName);
            } else {
                int[] path = solver.reconstructPath(timeRes, config.homeStopId, destId);
                if (path.length == 0) {
                    System.out.println("No open route to " + stopName(stops, destId));
                } else {
                    System.out.println("Fastest time: " + timeRes.dist[destId] + " min");
                    System.out.print("Path: ");
                    for (int i = 0; i < path.length; i++) {
                        if (i > 0)
                            System.out.print(" -> ");
                        System.out.print(stopName(stops, path[i]) + " (" + path[i] + ")");
                    }
                    System.out.println();
                }
            }
        }

        RouteSorter sorter = new RouteSorter();
        RouteSorter.Entry[] reachable = new RouteSorter.Entry[stops.size()];
        int count = 0;
        for (int i = 0; i < stops.size(); i++) {
            int id = stops.get(i).id;
            if (id != config.homeStopId && id < timeRes.dist.length && timeRes.dist[id] < DijkstraSolver.INF) {
                reachable[count++] = new RouteSorter.Entry(id, timeRes.dist[id]);
            }
        }
        sorter.sortByCost(reachable, count);

        System.out.println("\n--- TOP 5 NEAREST STOPS BY TIME ---");
        for (int i = 0; i < Math.min(5, count); i++) {
            System.out.printf("%d. %s (%d) - %d min%n",
                    i + 1, stopName(stops, reachable[i].stopId), reachable[i].stopId, reachable[i].cost);
        }

        scanner.close();
    }

    private static String stopName(StopStore stops, int id) {
        Stop s = stops.getById(id);
        return s != null ? s.name : "Stop" + id;
    }
}
