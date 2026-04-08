package cpuscheduler;


public class Process {
    private int pid;
    private int arrivalTime;
    private int burstTime;
    private int priority;
    private int remainingTime;

    // Constructor
    public Process(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
    }

    // for non priority algorithms
    public Process(int pid, int arrivalTime, int burstTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    // Getters
    public int getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getPriority() { return priority; }
    public int getRemainingTime() { return remainingTime; }

    // Setters
    public void setRemainingTime(int remainingTime) { this.remainingTime = remainingTime; }
    public void setPriority(int priority) { this.priority = priority; }

    public void setArrivalTime(int i) {
        this.arrivalTime = i;
    }
}
