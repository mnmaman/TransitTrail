public class NetworkRoad extends Road {
    public int adjustedTimeMin;
    public boolean closed;
    public boolean congested;

    public NetworkRoad(int roadId, int stopA, int stopB, int routeNo, int timeMin, int fareRs, int adjustedTimeMin) {
        super(roadId, stopA, stopB, routeNo, timeMin, fareRs);
        this.adjustedTimeMin = adjustedTimeMin;
    }
}
