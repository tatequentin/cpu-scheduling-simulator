public class ProcessJob {

    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    public ProcessJob(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    public int getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return "P" + pid +
                " (arr=" + arrivalTime +
                ", burst=" + burstTime +
                ", prio=" + priority + ")";
    }
}
