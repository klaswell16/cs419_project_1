
import java.util.*;

public class SJF extends Algorithm {

    private final List<Process> processesToArrive;
    private final PriorityQueue<Process> readyQueue;
    private int now = 0;

    public SJF(List<Process> allProcessList){
        super(allProcessList);
        processesToArrive = new ArrayList<>(allProcessList);
        readyQueue = new PriorityQueue<>((p1, p2) -> {
            if (p1.getBurstTime() != p2.getBurstTime()) {
                return p1.getBurstTime() - p2.getBurstTime();
            }
            return p1.getArrivalTime() - p2.getArrivalTime();
        });
    }

    @Override
    public void schedule() {
        System.out.println("Shortest Job First (Non-preemptive):");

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
                    Process nextProcess = processesToArrive.get(0);
                    now = nextProcess.getArrivalTime();
                    continue;
                } else {
                    break;
                }
            }

            Process currentProcess = readyQueue.poll();

            int runTime = currentProcess.getBurstTime();
            System.out.print("At time " + now + ": ");
            CPU.run(currentProcess, runTime);

            now += runTime;
            currentProcess.setRemainingTime(0);
            currentProcess.setFinishTime(now);
        }
    }
}
