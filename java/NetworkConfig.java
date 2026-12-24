public class NetworkConfig {
    public final int regLastTwo;
    public final int R;
    public final int homeStopId;
    public final int closedDigit;
    public final int congestDivisor;
    public final int congestPenaltyMin;

    public NetworkConfig(int regLastTwo) {
        this.regLastTwo = regLastTwo;
        this.R = regLastTwo;
        this.closedDigit = R % 10;
        this.congestDivisor = (R % 4) + 3;
        this.congestPenaltyMin = ((R % 5) + 1) * 5;
        this.homeStopId = (R % 50) + 1;
    }
}
