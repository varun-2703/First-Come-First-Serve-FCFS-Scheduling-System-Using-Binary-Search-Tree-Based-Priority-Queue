import java.util.*;

// Process Entity Class
class Process {
    int processId;
    String processName;
    int executionTime;
    int arrivalTime;
    int completionTime;
    int turnaroundTime;
    int waitingTime;

    public Process(int processId, String processName, int executionTime, int arrivalTime) {
        this.processId = processId;
        this.processName = processName;
        this.executionTime = executionTime;
        this.arrivalTime = arrivalTime;
    }

    @Override
    public String toString() {
        return String.format("P%d (%s)", processId, processName);
    }
}

// Binary Search Tree Node
class BSTNode {
    Process process;
    BSTNode left;
    BSTNode right;

    public BSTNode(Process process) {
        this.process = process;
        this.left = null;
        this.right = null;
    }
}

// Binary Search Tree based Priority Queue for FCFS
class BSTBasedPriorityQueue {
    private BSTNode root;

    public BSTBasedPriorityQueue() {
        this.root = null;
    }

    // Insert process based on arrival time (FCFS)
    public void insert(Process process) {
        root = insertRec(root, process);
    }

    private BSTNode insertRec(BSTNode node, Process process) {
        if (node == null) {
            return new BSTNode(process);
        }

        // For FCFS: Compare by arrival time first, then by process ID
        if (process.arrivalTime < node.process.arrivalTime ||
                (process.arrivalTime == node.process.arrivalTime &&
                        process.processId < node.process.processId)) {
            node.left = insertRec(node.left, process);
        } else {
            node.right = insertRec(node.right, process);
        }

        return node;
    }

    // Extract minimum (earliest arrival time)
    public Process extractMin() {
        if (root == null) return null;

        BSTNode[] result = new BSTNode[2]; // [minNode, parent]
        findMin(root, null, result);

        if (result[0] != null) {
            Process minProcess = result[0].process;
            root = deleteNode(root, minProcess);
            return minProcess;
        }
        return null;
    }

    private void findMin(BSTNode node, BSTNode parent, BSTNode[] result) {
        if (node == null) return;

        if (node.left == null) {
            result[0] = node;
            result[1] = parent;
        } else {
            findMin(node.left, node, result);
        }
    }

    private BSTNode deleteNode(BSTNode node, Process process) {
        if (node == null) return null;

        if (process.arrivalTime < node.process.arrivalTime ||
                (process.arrivalTime == node.process.arrivalTime &&
                        process.processId < node.process.processId)) {
            node.left = deleteNode(node.left, process);
        } else if (process.arrivalTime > node.process.arrivalTime ||
                (process.arrivalTime == node.process.arrivalTime &&
                        process.processId > node.process.processId)) {
            node.right = deleteNode(node.right, process);
        } else {
            // Node to delete found
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // Node has two children
            BSTNode minRight = findMinNode(node.right);
            node.process = minRight.process;
            node.right = deleteNode(node.right, minRight.process);
        }
        return node;
    }

    private BSTNode findMinNode(BSTNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    public boolean isEmpty() {
        return root == null;
    }
}

// FCFS Scheduler
class FCFSScheduler {
    private List<Process> processes;
    private List<Process> scheduledProcesses;

    public FCFSScheduler() {
        processes = new ArrayList<>();
        scheduledProcesses = new ArrayList<>();
    }

    public void addProcess(int processId, String processName, int executionTime, int arrivalTime) {
        processes.add(new Process(processId, processName, executionTime, arrivalTime));
    }

    public void schedule() {
        if (processes.isEmpty()) {
            System.out.println("No processes to schedule!");
            return;
        }

        // Create BST-based Priority Queue
        BSTBasedPriorityQueue pq = new BSTBasedPriorityQueue();

        // Insert all processes into the priority queue
        for (Process p : processes) {
            pq.insert(p);
        }

        // Extract processes in FCFS order and calculate times
        int currentTime = 0;
        scheduledProcesses.clear();

        while (!pq.isEmpty()) {
            Process p = pq.extractMin();

            // If CPU is idle, jump to arrival time
            if (currentTime < p.arrivalTime) {
                currentTime = p.arrivalTime;
            }

            // Calculate times
            p.completionTime = currentTime + p.executionTime;
            p.turnaroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.executionTime;

            currentTime = p.completionTime;
            scheduledProcesses.add(p);
        }
    }

    public void displayResults() {
        if (scheduledProcesses.isEmpty()) {
            System.out.println("No scheduled processes. Run schedule() first!");
            return;
        }

        System.out.println("\n" + "=".repeat(100));
        System.out.println("                          FCFS SCHEDULING RESULTS");
        System.out.println("=".repeat(100));

        System.out.printf("%-12s %-20s %-15s %-15s %-15s %-15s %-15s%n",
                "Process ID", "Process Name", "Arrival Time", "Execution Time",
                "Completion", "Turnaround", "Waiting Time");
        System.out.println("-".repeat(100));

        double totalTAT = 0, totalWT = 0;

        for (Process p : scheduledProcesses) {
            System.out.printf("%-12d %-20s %-15d %-15d %-15d %-15d %-15d%n",
                    p.processId, p.processName, p.arrivalTime, p.executionTime,
                    p.completionTime, p.turnaroundTime, p.waitingTime);
            totalTAT += p.turnaroundTime;
            totalWT += p.waitingTime;
        }

        System.out.println("=".repeat(100));

        int n = scheduledProcesses.size();
        System.out.printf("\nAverage Turnaround Time: %.2f units%n", totalTAT / n);
        System.out.printf("Average Waiting Time: %.2f units%n", totalWT / n);

        // Display Gantt Chart
        displayGanttChart();
    }

    private void displayGanttChart() {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("                          GANTT CHART");
        System.out.println("=".repeat(100));

        // Top border
        System.out.print("|");
        for (Process p : scheduledProcesses) {
            int width = Math.max(10, p.executionTime * 2);
            System.out.print("-".repeat(width) + "|");
        }
        System.out.println();

        // Process names
        System.out.print("|");
        for (Process p : scheduledProcesses) {
            int width = Math.max(10, p.executionTime * 2);
            String label = p.toString();
            int padding = (width - label.length()) / 2;
            System.out.print(" ".repeat(padding) + label +
                    " ".repeat(width - padding - label.length()) + "|");
        }
        System.out.println();

        // Bottom border
        System.out.print("|");
        for (Process p : scheduledProcesses) {
            int width = Math.max(10, p.executionTime * 2);
            System.out.print("-".repeat(width) + "|");
        }
        System.out.println();

        // Timeline
        int currentTime = scheduledProcesses.get(0).arrivalTime;
        System.out.print(currentTime);
        for (Process p : scheduledProcesses) {
            int width = Math.max(10, p.executionTime * 2);
            String time = String.valueOf(p.completionTime);
            System.out.print(" ".repeat(width - time.length() + 1) + time);
        }
        System.out.println("\n");
    }
}

// Main class
class FCFSSchedulingSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FCFSScheduler scheduler = new FCFSScheduler();

        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║     FIRST COME FIRST SERVE (FCFS) SCHEDULING SYSTEM            ║");
        System.out.println("║     Using Binary Search Tree Based Priority Queue              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");

        System.out.print("\nEnter the number of processes: ");
        int n = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        System.out.println("\nEnter process details:");
        System.out.println("-".repeat(60));

        for (int i = 0; i < n; i++) {
            System.out.println("\nProcess " + (i + 1) + ":");

            System.out.print("  Process ID: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.print("  Process Name: ");
            String name = scanner.nextLine();

            System.out.print("  Execution Time: ");
            int execTime = scanner.nextInt();

            System.out.print("  Arrival Time: ");
            int arrivalTime = scanner.nextInt();

            scheduler.addProcess(id, name, execTime, arrivalTime);
        }

        // Perform scheduling
        scheduler.schedule();

        // Display results
        scheduler.displayResults();

        scanner.close();
    }
}