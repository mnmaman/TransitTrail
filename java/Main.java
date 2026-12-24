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

        System.out.print("\nSource stop name (press Enter for home stop): ");
        String srcInput = scanner.nextLine().trim();
        int sourceId = config.homeStopId;
        if (!srcInput.isEmpty()) {
            int found = nameTable.get(srcInput);
            if (found == -1) {
                System.out.println("Source stop not found, using home stop.");
            } else {
                sourceId = found;
            }
        }

        System.out.print("Cost mode (time / fare): ");
        String modeInput = scanner.nextLine().trim().toLowerCase();
        int mode = modeInput.equals("fare") ? DijkstraSolver.MODE_FARE : DijkstraSolver.MODE_TIME;
        String unit = (mode == DijkstraSolver.MODE_FARE) ? "Rs" : "min";

        DijkstraSolver solver = new DijkstraSolver();
        DijkstraSolver.Result res = solver.solve(graph, sourceId, stops.maxId(), mode);

        System.out.print("Destination stop name (or press Enter to skip): ");
        String destName = scanner.nextLine().trim();
        if (!destName.isEmpty()) {
            int destId = nameTable.get(destName);
            if (destId == -1) {
                System.out.println("Stop not found: " + destName);
            } else if (destId == sourceId) {
                System.out.println("Already at " + stopName(stops, sourceId) + " (0 " + unit + ").");
            } else {
                int[] path = solver.reconstructPath(res, sourceId, destId);
                if (path.length == 0) {
                    System.out.println("No open route to " + stopName(stops, destId));
                } else {
                    System.out.println("Total cost (" + (mode == DijkstraSolver.MODE_FARE ? "fare" : "time") + "): "
                            + res.dist[destId] + " " + unit);
                    for (int i = 0; i < path.length - 1; i++) {
                        int from = path[i];
                        int to = path[i + 1];
                        int routeNo = res.prevRoute[to];
                        System.out.printf("  %s (%d) -> %s (%d) | Bus Route %d%n",
                                stopName(stops, from), from, stopName(stops, to), to, routeNo);
                    }
                }
            }
        }

        RouteSorter sorter = new RouteSorter();
        RouteSorter.Entry[] reachable = new RouteSorter.Entry[stops.size()];
        int count = 0;
        for (int i = 0; i < stops.size(); i++) {
            int id = stops.get(i).id;
            if (id != sourceId && id < res.dist.length && res.dist[id] < DijkstraSolver.INF) {
                reachable[count++] = new RouteSorter.Entry(id, res.dist[id]);
            }
        }
        sorter.sortByCost(reachable, count);

        System.out.println("\n--- ALL REACHABLE STOPS SORTED BY " + unit.toUpperCase() + " ---");
        for (int i = 0; i < count; i++) {
            System.out.printf("%d. %s (%d) - %d %s%n",
                    i + 1, stopName(stops, reachable[i].stopId), reachable[i].stopId, reachable[i].cost, unit);
        }

        scanner.close();
    }

    private static String stopName(StopStore stops, int id) {
        Stop s = stops.getById(id);
        return s != null ? s.name : "Stop" + id;
    }
}
