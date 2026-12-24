import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter R (last two digits of registration number): ");
        int r = scanner.nextInt();

        NetworkConfig config = new NetworkConfig(r);
        StopStore stops = new StopStore();
        RoadStore roads = new RoadStore();

        CsvLoader loader = new CsvLoader();
        int stopCount = loader.loadStops("stops.csv", stops);
        int roadCount = loader.loadRoads("roads.csv", roads, config);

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

        scanner.close();
    }

    private static String stopName(StopStore stops, int id) {
        Stop s = stops.getById(id);
        return s != null ? s.name : "Stop" + id;
    }
}
