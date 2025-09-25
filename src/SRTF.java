import java.util.*;

public class SRTF extends Algorithm {

    private final List<Process> processesToArrive;
    private final PriorityQueue<Process> readyQueue;
    private int now = 0;

    public SRTF(List<Process> allProcesses){
        super(allProcesses);
        processesToArrive = new ArrayList<>(allProcesses);
        readyQueue = new PriorityQueue<>((p1, p2) -> {
            if (p1.getRemainingTime() != p2.getRemainingTime()) {
                return p1.getRemainingTime() - p2.getRemainingTime();
            }
            return p1.getArrivalTime() - p2.getArrivalTime();
        });
    }

    @Override
    public void schedule() {
        System.out.println("Shortest Remaining Time First:");

        Process currentProcess = null;
        int previousTime = 0;

        while (!readyQueue.isEmpty() || !processesToArrive.isEmpty()) {
            Iterator<Process> iterator = processesToArrive.iterator();
            while (iterator.hasNext()) {
                Process p = iterator.next();
                if (p.getArrivalTime() <= now) {
                    readyQueue.add(p);
                    iterator.remove();
                }
            }

            if (readyQueue.isEmpty()) {
                if (!processesToArrive.isEmpty()) {
                    now = processesToArrive.get(0).getArrivalTime();
                    continue;
                } else {
                    break;
                }
            }

            Process nextProcess = readyQueue.peek();

            if (currentProcess != nextProcess) {
                if (currentProcess != null && currentProcess.getRemainingTime() > 0) {
                    int runTime = now - previousTime;
                    if (runTime > 0) {
                        System.out.print("At time " + previousTime + ": ");
                        CPU.run(currentProcess, runTime);
                    }
                }

                currentProcess = nextProcess;
                previousTime = now;
            }

            int nextEventTime = Integer.MAX_VALUE;

            if (!processesToArrive.isEmpty()) {
                nextEventTime = Math.min(nextEventTime, processesToArrive.get(0).getArrivalTime());
            }

            if (currentProcess != null) {
                nextEventTime = Math.min(nextEventTime, now + currentProcess.getRemainingTime());
            }

            if (nextEventTime == Integer.MAX_VALUE) {
                break;
            }

            int runDuration = nextEventTime - now;
            now = nextEventTime;

            if (runDuration == currentProcess.getRemainingTime()) {
                System.out.print("At time " + previousTime + ": ");
                CPU.run(currentProcess, runDuration);
                currentProcess.setRemainingTime(0);
                currentProcess.setFinishTime(now);
                readyQueue.remove(currentProcess);
                currentProcess = null;
            }
        }

        if (currentProcess != null && currentProcess.getRemainingTime() > 0) {
            int runTime = currentProcess.getRemainingTime();
            System.out.print("At time " + previousTime + ": ");
            CPU.run(currentProcess, runTime);
            currentProcess.setRemainingTime(0);
            currentProcess.setFinishTime(now + runTime);
        }
    }
}
