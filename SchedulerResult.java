import java.util.List;
import java.util.Map;

public class SchedulerResult {

    private final String algorithmName;
    private final List<ScheduledSlice> slices;
    private final Map<Integer, Integer> waitingTimes;
    private final Map<Integer, Integer> turnaroundTimes;
    private final double avgWaiting;
    private final double avgTurnaround;

    public SchedulerResult(
            String algorithmName,
            List<ScheduledSlice> slices,
            Map<Integer, Integer> waitingTimes,
            Map<Integer, Integer> turnaroundTimes,
            double avgWaiting,
            double avgTurnaround) {

        this.algorithmName = algorithmName;
        this.slices = slices;
        this.waitingTimes = waitingTimes;
        this.turnaroundTimes = turnaroundTimes;
        this.avgWaiting = avgWaiting;
        this.avgTurnaround = avgTurnaround;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public List<ScheduledSlice> getSlices() {
        return slices;
    }

    public Map<Integer, Integer> getWaitingTimes() {
        return waitingTimes;
    }

    public Map<Integer, Integer> getTurnaroundTimes() {
        return turnaroundTimes;
    }

    public double getAvgWaiting() {
        return avgWaiting;
    }

    public double getAvgTurnaround() {
        return avgTurnaround;
    }
}
