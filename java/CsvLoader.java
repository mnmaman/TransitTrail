import java.io.*;

public class CsvLoader {

    public int loadStops(String path, Stop[] stops) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                int id = Integer.parseInt(p[0].trim());
                stops[id] = new Stop(id, p[1].trim(), p[2].trim());
                count++;
            }
        }
        return count;
    }

    public int loadRoads(String path, NetworkRoad[] roads, NetworkConfig config) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                int roadId = Integer.parseInt(p[0].trim());
                int stopA = Integer.parseInt(p[1].trim());
                int stopB = Integer.parseInt(p[2].trim());
                int routeNo = Integer.parseInt(p[3].trim());
                int timeMin = Integer.parseInt(p[4].trim());
                int fareRs = Integer.parseInt(p[5].trim());

                NetworkRoad r = new NetworkRoad(roadId, stopA, stopB, routeNo, timeMin, fareRs, timeMin);

                if (roadId % 10 == config.closedDigit) {
                    r.closed = true;
                } else if (roadId % config.congestDivisor == 0) {
                    r.congested = true;
                    r.adjustedTimeMin = timeMin + config.congestPenaltyMin;
                }

                roads[count++] = r;
            }
        }
        return count;
    }
}
