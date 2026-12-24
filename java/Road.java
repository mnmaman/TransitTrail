public class Road {
    public final int roadId;
    public final int stopA;
    public final int stopB;
    public final int routeNo;
    public final int timeMin;
    public final int fareRs;

    public Road(int roadId, int stopA, int stopB, int routeNo, int timeMin, int fareRs) {
        this.roadId = roadId;
        this.stopA = stopA;
        this.stopB = stopB;
        this.routeNo = routeNo;
        this.timeMin = timeMin;
        this.fareRs = fareRs;
    }
}
