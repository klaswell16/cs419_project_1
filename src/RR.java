import java.util.*;

public class RR extends Algorithm {

    private final Queue<Process> processesToArrive;
    private final Queue<Process> readyQueue;
    private int now = 0;
    private int timeQuantum;

    public RR(List<Process> allProcesses){
        super(allProcesses);
        processesToArrive = new LinkedList<>(allProcesses);
        readyQueue = new LinkedList<>();


        this.timeQuantum = 10; // Use 5 for schedule1.txt, 10 for schedule2.txt
    }

    @Override
    public void schedule() {
        System.out.println("Round Robin (Quantum=" + timeQuantum + "):");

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
                    Process nextProcess = null;
                    for (Process p : processesToArrive) {
                        if (nextProcess == null || p.getArrivalTime() < nextProcess.getArrivalTime()) {
                            nextProcess = p;
                        }
                    }
                    if (nextProcess != null) {
                        now = nextProcess.getArrivalTime();
                        continue;
                    }
                } else {
                    break;
                }
            }

            Process currentProcess = readyQueue.poll();

            int runTime = Math.min(timeQuantum, currentProcess.getRemainingTime());

            System.out.print("At time " + now + ": ");
            CPU.run(currentProcess, runTime);

            now += runTime;
            currentProcess.setRemainingTime(currentProcess.getRemainingTime() - runTime);

            iterator = processesToArrive.iterator();
            while (iterator.hasNext()) {
                Process p = iterator.next();
                if (p.getArrivalTime() <= now) {
                    readyQueue.add(p);
                    iterator.remove();
                }
            }

            if (currentProcess.getRemainingTime() > 0) {
                readyQueue.add(currentProcess);
            } else {
                currentProcess.setFinishTime(now);
            }
        }
    }

    public void setTimeQuantum(int quantum) {
        this.timeQuantum = quantum;
    }
}
