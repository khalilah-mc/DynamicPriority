import java.util.*;

class Process {
    int id;
    int arrivalTime;
    int burstTime;
    int remainingBurst;
    int relativeDeadline;
    int absoluteDeadline;
    int completionTime;
    boolean isFinished;

    public Process(int id, int arrivalTime, int burstTime, int relativeDeadline) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingBurst = burstTime;
        this.relativeDeadline = relativeDeadline;
        this.absoluteDeadline = arrivalTime + relativeDeadline;
        this.isFinished = false;
    }
}

public class DynamicPrioritySimulator {

    public static void main(String[] args) {
        int totalProcessesToSimulate = 100;
        List<Process> processList = generateInputSet(totalProcessesToSimulate);
        
        System.out.println("Starting Preemptive Dynamic Priority Simulation for " + totalProcessesToSimulate + " processes...\n");
        simulateDPS(processList);
        printReport(processList);
    }

    /**
     * Generates processes based on the specific cyclic constraints of the assignment.
     */
    public static List<Process> generateInputSet(int count) {
        List<Process> list = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            // Calculate Arrival Time: 
            // 0-9 arrive at 0. After that, one arrives every 5 time-units.
            int arrival = (i < 10) ? 0 : (i - 9) * 5;
            
            // Calculate Burst Time: 5, 10, 15... 50, repeating cycle of 10
            int burst = ((i % 10) + 1) * 5;
            
            // Calculate Relative Deadline: 10, 20, 30... 100, repeating cycle of 10
            int relDeadline = ((i % 10) + 1) * 10;
            
            list.add(new Process(i, arrival, burst, relDeadline));
        }
        return list;
    }

    /**
     * Core Preemptive Dynamic Priority Scheduling Engine
     */
    public static void simulateDPS(List<Process> processes) {
        int currentTime = 0;
        int completedCount = 0;
        int totalProcesses = processes.size();

        // Run tick by tick until all processes are complete
        while (completedCount < totalProcesses) {
            Process selectedProcess = null;
            double highestPriority = -Double.MAX_VALUE;

            // Evaluate dynamic priority for all ready processes
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !p.isFinished) {
                    
                    // Base priority: shorter deadline = higher priority
                    double basePriority = 1000.0 - p.relativeDeadline;
                    
                    // Wait time: time spent in system minus time actually executing
                    int timeInSystem = currentTime - p.arrivalTime;
                    int executionTime = p.burstTime - p.remainingBurst;
                    int waitTime = timeInSystem - executionTime;
                    
                    // Dynamic Priority Formula: Base + Aging (Wait Time)
                    double dynamicPriority = basePriority + waitTime;

                    if (dynamicPriority > highestPriority) {
                        highestPriority = dynamicPriority;
                        selectedProcess = p;
                    }
                }
            }

            // Execute the selected process for 1 time unit
            if (selectedProcess != null) {
                selectedProcess.remainingBurst--;
                currentTime++; // CPU ticks forward

                // If process finishes during this tick
                if (selectedProcess.remainingBurst == 0) {
                    selectedProcess.completionTime = currentTime;
                    selectedProcess.isFinished = true;
                    completedCount++;
                }
            } else {
                // If no process has arrived yet, CPU sits idle
                currentTime++;
            }
        }
    }

    /**
     * Prints the final simulation results
     */
    public static void printReport(List<Process> processes) {
        System.out.println("==========================================================================");
        System.out.printf("%-5s | %-10s | %-10s | %-15s | %-15s\n", 
                          "ID", "Arrival", "Burst", "Abs Deadline", "Completion Time");
        System.out.println("==========================================================================");
        
        for (Process p : processes) {
            System.out.printf("%-5d | %-10d | %-10d | %-15d | %-15d\n", 
                p.id, p.arrivalTime, p.burstTime, p.absoluteDeadline, p.completionTime);
        }
        System.out.println("==========================================================================");
        System.out.println("Simulation Complete. Total Processes: " + processes.size());
    }
}