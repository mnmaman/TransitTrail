import java.io.*;

public class CsvLoader {

    public int loadStops(String path, StopStore store) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split(",");
                int id = Integer.parseInt(p[0].trim());
                String name = p[1].trim();
                String district = p[2].trim();
                store.add(new Stop(id, name, district));
                count++;
            }
        }
        return count;
    }

    public int loadRoads(String path, RoadStore store, NetworkConfig config) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split(",");
                int roadId = Integer.parseInt(p[0].trim());
                int stopA = Integer.parseInt(p[1].trim());
                int stopB = Integer.parseInt(p[2].trim());
                int routeNo = Integer.parseInt(p[3].trim());
                int timeMin = Integer.parseInt(p[4].trim());
                int fareRs = Integer.parseInt(p[5].trim());

                NetworkRoad road = new NetworkRoad(roadId, stopA, stopB, routeNo, timeMin, fareRs, timeMin);

                if (roadId % 10 == config.closedDigit) {
                    road.closed = true;
                } else if (roadId % config.congestDivisor == 0) {
                    road.congested = true;
                    road.adjustedTimeMin = timeMin + config.congestPenaltyMin;
                } else {
                    road.adjustedTimeMin = timeMin;
                }

                store.add(road);
                count++;
            }
        }
        return count;
    }
}
