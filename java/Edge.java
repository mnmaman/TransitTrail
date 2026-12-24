public class Edge {
    public final int toStop;
    public final int routeNo;
    public final int timeMin;
    public final int fareRs;
    public Edge next;

    public Edge(int toStop, int routeNo, int timeMin, int fareRs, Edge next) {
        this.toStop = toStop;
        this.routeNo = routeNo;
        this.timeMin = timeMin;
        this.fareRs = fareRs;
        this.next = next;
    }
}
