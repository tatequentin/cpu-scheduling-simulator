import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class CpuSchedulingAlgorithms {

    // FCFS

    public static SchedulerResult runFcfs(List<ProcessJob> inputJobs) {
        List<ProcessJob> jobs = new ArrayList<>(inputJobs);
        jobs.sort(Comparator.comparingInt(ProcessJob::getArrivalTime)
                .thenComparingInt(ProcessJob::getPid));

        int currentTime = 0;
        List<ScheduledSlice> slices = new ArrayList<>();
        Map<Integer, Integer> finishTimes = new HashMap<>();

        for (ProcessJob job : jobs) {
            if (currentTime < job.getArrivalTime()) {
                currentTime = job.getArrivalTime();
            }
            int start = currentTime;
            int end = start + job.getBurstTime();

            slices.add(new ScheduledSlice(job, start, end));
            finishTimes.put(job.getPid(), end);
            currentTime = end;
        }

        return buildResult("FCFS", jobs, slices, finishTimes);
    }

    // SJF (non-preemptive)

    public static SchedulerResult runSjf(List<ProcessJob> inputJobs) {
        List<ProcessJob> jobs = new ArrayList<>(inputJobs);
        jobs.sort(Comparator.comparingInt(ProcessJob::getArrivalTime)
                .thenComparingInt(ProcessJob::getPid));

        int totalJobs = jobs.size();
        int finishedJobs = 0;
        int currentTime = 0;
        int index = 0;

        List<ScheduledSlice> slices = new ArrayList<>();
        Map<Integer, Integer> finishTimes = new HashMap<>();
        List<ProcessJob> readyList = new ArrayList<>();

        while (finishedJobs < totalJobs) {
            // Bring in all jobs that have arrived by currentTime
            while (index < totalJobs && jobs.get(index).getArrivalTime() <= currentTime) {
                readyList.add(jobs.get(index));
                index++;
            }

            if (readyList.isEmpty()) {
                // If nothing is ready, jump to next arrival !
                if (index < totalJobs) {
                    currentTime = jobs.get(index).getArrivalTime();
                    continue;
                } else {
                    break;
                }
            }

            // just pick a job with the smallest burst time
            readyList.sort(Comparator
                    .comparingInt(ProcessJob::getBurstTime)
                    .thenComparingInt(ProcessJob::getArrivalTime)
                    .thenComparingInt(ProcessJob::getPid));

            ProcessJob nextJob = readyList.remove(0);

            int start = currentTime;
            int end = start + nextJob.getBurstTime();
            slices.add(new ScheduledSlice(nextJob, start, end));
            finishTimes.put(nextJob.getPid(), end);

            currentTime = end;
            finishedJobs++;
        }

        return buildResult("SJF (non-preemptive)", jobs, slices, finishTimes);
    }

    // Priority (non-preemptive)

    public static SchedulerResult runPriority(List<ProcessJob> inputJobs) {
        List<ProcessJob> jobs = new ArrayList<>(inputJobs);
        jobs.sort(Comparator.comparingInt(ProcessJob::getArrivalTime)
                .thenComparingInt(ProcessJob::getPid));

        int totalJobs = jobs.size();
        int finishedJobs = 0;
        int currentTime = 0;
        int index = 0;

        List<ScheduledSlice> slices = new ArrayList<>();
        Map<Integer, Integer> finishTimes = new HashMap<>();
        List<ProcessJob> readyList = new ArrayList<>();

        while (finishedJobs < totalJobs) {
            while (index < totalJobs && jobs.get(index).getArrivalTime() <= currentTime) {
                readyList.add(jobs.get(index));
                index++;
            }

            if (readyList.isEmpty()) {
                if (index < totalJobs) {
                    currentTime = jobs.get(index).getArrivalTime();
                    continue;
                } else {
                    break;
                }
            }

            //  a smaller priority value means "higher" priority !
            readyList.sort(Comparator
                    .comparingInt(ProcessJob::getPriority)
                    .thenComparingInt(ProcessJob::getArrivalTime)
                    .thenComparingInt(ProcessJob::getPid));

            ProcessJob nextJob = readyList.remove(0);

            int start = currentTime;
            int end = start + nextJob.getBurstTime();
            slices.add(new ScheduledSlice(nextJob, start, end));
            finishTimes.put(nextJob.getPid(), end);

            currentTime = end;
            finishedJobs++;
        }

        return buildResult("Priority (non-preemptive)", jobs, slices, finishTimes);
    }

    // Round Robin

    public static SchedulerResult runRoundRobin(List<ProcessJob> inputJobs, int timeQuantum) {
        if (timeQuantum <= 0) {
            throw new IllegalArgumentException("Time quantum should be > 0");
        }

        List<ProcessJob> jobs = new ArrayList<>(inputJobs);
        jobs.sort(Comparator.comparingInt(ProcessJob::getArrivalTime)
                .thenComparingInt(ProcessJob::getPid));

        class RunningJob {
            ProcessJob job;
            int remainingTime;

            RunningJob(ProcessJob job) {
                this.job = job;
                this.remainingTime = job.getBurstTime();
            }
        }

        int totalJobs = jobs.size();
        int finishedJobs = 0;
        int currentTime = 0;
        int index = 0;

        Queue<RunningJob> readyQueue = new LinkedList<>();
        Map<Integer, Integer> finishTimes = new HashMap<>();
        List<ScheduledSlice> slices = new ArrayList<>();

        // If first job arrives later than 0, just start at its arrival
        if (!jobs.isEmpty()) {
            currentTime = jobs.get(0).getArrivalTime();
        }

        // this isa helper to add newly arrived jobs !
        while (index < totalJobs && jobs.get(index).getArrivalTime() <= currentTime) {
            readyQueue.add(new RunningJob(jobs.get(index)));
            index++;
        }

        while (!readyQueue.isEmpty() || index < totalJobs) {
            if (readyQueue.isEmpty()) {
                // JUMP to next arrival if nothing is in queue
                currentTime = jobs.get(index).getArrivalTime();
                while (index < totalJobs && jobs.get(index).getArrivalTime() <= currentTime) {
                    readyQueue.add(new RunningJob(jobs.get(index)));
                    index++;
                }
                continue;
            }

            RunningJob running = readyQueue.poll();
            int runTime = Math.min(timeQuantum, running.remainingTime);
            int start = currentTime;
            int end = start + runTime;

            slices.add(new ScheduledSlice(running.job, start, end));
            currentTime = end;
            running.remainingTime -= runTime;

            // Add any jobs that arrived during this time slice
            while (index < totalJobs && jobs.get(index).getArrivalTime() <= currentTime) {
                readyQueue.add(new RunningJob(jobs.get(index)));
                index++;
            }

            if (running.remainingTime > 0) {
                // Put it back in queue if it still has burst left
                readyQueue.add(running);
            } else {
                finishTimes.put(running.job.getPid(), currentTime);
                finishedJobs++;
            }
        }

        return buildResult("Round Robin (q=" + timeQuantum + ")", jobs, slices, finishTimes);
    }

    // i needed this helper to build metrics, in order to keep my UI section more simplified!

    private static SchedulerResult buildResult(
            String name,
            List<ProcessJob> jobs,
            List<ScheduledSlice> slices,
            Map<Integer, Integer> finishTimes) {

        Map<Integer, Integer> waitingTimes = new HashMap<>();
        Map<Integer, Integer> turnaroundTimes = new HashMap<>();

        double sumWaiting = 0;
        double sumTurnaround = 0;

        for (ProcessJob job : jobs) {
            int pid = job.getPid();
            int finish = finishTimes.getOrDefault(pid, 0);

            int turnaround = finish - job.getArrivalTime();
            int waiting = turnaround - job.getBurstTime();

            if (waiting < 0) {
                waiting = 0; // my research said this was good as a 'just in case'
            }

            waitingTimes.put(pid, waiting);
            turnaroundTimes.put(pid, turnaround);

            sumWaiting += waiting;
            sumTurnaround += turnaround;
        }

        double avgWaiting = jobs.isEmpty() ? 0 : sumWaiting / jobs.size();
        double avgTurnaround = jobs.isEmpty() ? 0 : sumTurnaround / jobs.size();

        return new SchedulerResult(name, slices, waitingTimes, turnaroundTimes, avgWaiting, avgTurnaround);
    }
}
