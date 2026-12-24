import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter R (last two digits of registration number): ");
        int r = scanner.nextInt();

        NetworkConfig config = new NetworkConfig(r);
        Stop[] stops = new Stop[51];
        NetworkRoad[] roads = new NetworkRoad[200];

        CsvLoader loader = new CsvLoader();
        int stopCount = loader.loadStops("stops.csv", stops);
        int roadCount = loader.loadRoads("roads.csv", roads, config);

        Stop home = stops[config.homeStopId];
        System.out.println("R = " + config.R);
        System.out.println("Home Stop: " + config.homeStopId + " - " + (home != null ? home.name : "Unknown"));
        System.out.println("Stops loaded: " + stopCount + ", Roads read: " + roadCount);

        System.out.println("\n--- CLOSED ROADS ---");
        int closedCount = 0;
        for (int i = 0; i < roadCount; i++) {
            NetworkRoad rRoad = roads[i];
            if (rRoad.closed) {
                closedCount++;
                System.out.printf(
                        "Road %d: %s (%d) <-> %s (%d) | Route %d | %d min | Rs %d%n",
                        rRoad.roadId, stopName(stops, rRoad.stopA), rRoad.stopA,
                        stopName(stops, rRoad.stopB), rRoad.stopB, rRoad.routeNo, rRoad.timeMin, rRoad.fareRs);
            }
        }
        System.out.println("Total closed: " + closedCount);

        System.out.println("\n--- CONGESTED OPEN ROADS ---");
        int congestedCount = 0;
        for (int i = 0; i < roadCount; i++) {
            NetworkRoad rRoad = roads[i];
            if (!rRoad.closed && rRoad.congested) {
                congestedCount++;
                System.out.printf(
                        "Road %d: %s (%d) <-> %s (%d) | Route %d | %d -> %d min | Rs %d%n",
                        rRoad.roadId, stopName(stops, rRoad.stopA), rRoad.stopA,
                        stopName(stops, rRoad.stopB), rRoad.stopB, rRoad.routeNo,
                        rRoad.timeMin, rRoad.adjustedTimeMin, rRoad.fareRs);
            }
        }
        System.out.println("Total congested: " + congestedCount);

        scanner.close();
    }

    private static String stopName(Stop[] stops, int id) {
        if (id >= 0 && id < stops.length && stops[id] != null) {
            return stops[id].name;
        }
        return "Stop" + id;
    }
}
