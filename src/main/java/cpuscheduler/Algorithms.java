package cpuscheduler;

import eu.dariolucia.jfx.timeline.Timeline;
import eu.dariolucia.jfx.timeline.model.TaskLine;
import eu.dariolucia.jfx.timeline.model.TaskItem;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.TableView;
import javafx.util.Duration;

import java.time.Instant;
import java.util.*;

public class Algorithms {

    private final SchedulerController _schedulerController;
    Algorithms(SchedulerController schedulerController){
        _schedulerController = schedulerController;
    }

    // FCFS
    public void fcfs(int mode, TableView<Process> table, Timeline timeline, SchedulerController controller) {
        List<Process> processes = new ArrayList<>(table.getItems());
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));


        if (mode == 0) {
            // Static
            TaskLine cpuTaskLine = (TaskLine) timeline.getItems().getFirst();
            cpuTaskLine.getItems().clear();

            int currentTime = 0;
            for (Process p : processes) {
                if (currentTime < p.getArrivalTime()) {
                    currentTime = p.getArrivalTime();
                }
                controller.addFullBlock(String.valueOf(p.getPid()), currentTime, p.getBurstTime());
                currentTime += p.getBurstTime();
            }

        } else {
            // Live
            TaskLine cpuTaskLine = (TaskLine) timeline.getItems().getFirst();
            cpuTaskLine.getItems().clear();

            // Make a working copy with remaining time
            List<Process> workingProcesses = new ArrayList<>();
            for (Process p : processes) {
                workingProcesses.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime()));
            }

            int[] currentTime = {0};
            _schedulerController.updateLiveTime(0);

            PauseTransition tick = new PauseTransition(Duration.seconds(1));

            tick.setOnFinished(_ -> {

                if (workingProcesses.isEmpty()){
                    _schedulerController.startStaticBtn.setDisable(false);
                    _schedulerController.startLiveBtn.setDisable(false);
                    _schedulerController.liveStopped();
                    tick.stop();
                    return;
                }

//              Check for new processes added to table
                if (table.getItems().size() > workingProcesses.size()) {
                    for (Process newP : table.getItems()) {
                        boolean exists = false;
                        for (Process existing : workingProcesses) {
                            if (existing.getPid() == newP.getPid()) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            Process copy = new Process(newP.getPid(), newP.getArrivalTime(), newP.getBurstTime(), newP.getPriority());
                            workingProcesses.add(copy);
                            if (copy.getArrivalTime() < currentTime[0]) {
                                copy.setArrivalTime(currentTime[0]);
                                int t = currentTime[0];
                                for (Process original : table.getItems()) {
                                    if (original.getPid() == copy.getPid()) {
                                        original.setArrivalTime(t);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    workingProcesses.sort(Comparator.comparingInt(Process::getArrivalTime));
                }

                // Find first ready process
                Process p = null;
                for (Process proc : workingProcesses)
                {
                    if (proc.getRemainingTime() > 0 && proc.getArrivalTime() <= currentTime[0]) {
                        p = proc;
                        break;
                    }
                }

                if (p == null)
                {
                    currentTime[0]++;
                    _schedulerController.updateLiveTime(currentTime[0]);
                    tick.play();
                    return;
                }

                // Execute 1 second
                controller.updateGanttBlock(p, currentTime[0]);
                p.setRemainingTime(p.getRemainingTime() - 1);
                currentTime[0]++;
                _schedulerController.updateLiveTime(currentTime[0]);

                // Update UI table
                for (Process original : table.getItems()) {
                    if (original.getPid() == p.getPid()) {
                        original.setRemainingTime(p.getRemainingTime());
                        break;
                    }
                }
                table.refresh();

                // Check if any process still running
                boolean done = true;
                for (Process proc : workingProcesses) {
                    if (proc.getRemainingTime() > 0) {
                        done = false;
                        break;
                    }
                }

                if (!done) {
                    tick.play();
                }

                if (done) {
                    Platform.runLater(() -> {
                        _schedulerController.startStaticBtn.setDisable(false);
                        _schedulerController.startLiveBtn.setDisable(false);
                        _schedulerController.liveStopped();
                    });
                }

            });
            tick.play();
        }
    }

    // SJF Non-Preemptive
    public void sjfNonPreemptive(List<Process> processes, int mode, Timeline timeline, TableView<Process> table) {
        // TODO
    }

    // SJF Preemptive
    public void sjfPreemptive(List<Process> processes, int mode, Timeline timeline, TableView<Process> table) {
        // TODO
    }

    // Priority Non-Preemptive
    public void priorityNonPreemptive(List<Process> processes, int mode, Timeline timeline, TableView<Process> table) {
        // TODO
    }

    // Priority Preemptive
    public void priorityPreemptive(List<Process> processes, int mode, Timeline timeline, TableView<Process> table) {
        List<Process> sortedProcesses = new ArrayList<>(processes);
        sortedProcesses.sort(Comparator
                .comparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getPriority)
                .thenComparingInt(Process::getPid));

        if (mode == 0) {
            TaskLine cpuTaskLine = (TaskLine) timeline.getItems().getFirst();
            cpuTaskLine.getItems().clear();

            List<Process> workingProcesses = new ArrayList<>();
            for (Process process : sortedProcesses) {
                workingProcesses.add(new Process(process.getPid(), process.getArrivalTime(), process.getBurstTime(), process.getPriority()));
            }

            int currentTime = 0;
            while (true) {
                Process selectedProcess = null;
                for (Process process : workingProcesses) {
                    if (process.getRemainingTime() > 0 && process.getArrivalTime() <= currentTime) {
                        if (selectedProcess == null
                                || process.getPriority() < selectedProcess.getPriority()
                                || (process.getPriority() == selectedProcess.getPriority()
                                && (process.getArrivalTime() < selectedProcess.getArrivalTime()
                                || (process.getArrivalTime() == selectedProcess.getArrivalTime()
                                && process.getPid() < selectedProcess.getPid())))) {
                            selectedProcess = process;
                        }
                    }
                }

                if (selectedProcess == null) {
                    boolean finished = true;
                    for (Process process : workingProcesses) {
                        if (process.getRemainingTime() > 0) {
                            finished = false;
                            break;
                        }
                    }
                    if (finished) {
                        break;
                    }
                    currentTime++;
                    continue;
                }

                updateGanttBlock(timeline, selectedProcess, currentTime);
                selectedProcess.setRemainingTime(selectedProcess.getRemainingTime() - 1);
                currentTime++;
            }
            return;
        }

        TaskLine cpuTaskLine = (TaskLine) timeline.getItems().getFirst();
        cpuTaskLine.getItems().clear();

        List<Process> workingProcesses = new ArrayList<>();
        for (Process process : sortedProcesses) {
            workingProcesses.add(new Process(process.getPid(), process.getArrivalTime(), process.getBurstTime(), process.getPriority()));
        }

        int[] currentTime = {0};
        _schedulerController.updateLiveTime(0);
        PauseTransition tick = new PauseTransition(Duration.seconds(1));

        tick.setOnFinished(_ -> {
            if (workingProcesses.isEmpty()) {
                _schedulerController.startStaticBtn.setDisable(false);
                _schedulerController.startLiveBtn.setDisable(false);
                _schedulerController.liveStopped();
                tick.stop();
                return;
            }

            if (table.getItems().size() > workingProcesses.size()) {
                for (Process newProcess : table.getItems()) {
                    boolean exists = false;
                    for (Process existing : workingProcesses) {
                        if (existing.getPid() == newProcess.getPid()) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        Process copy = new Process(newProcess.getPid(), newProcess.getArrivalTime(), newProcess.getBurstTime(), newProcess.getPriority());
                        workingProcesses.add(copy);
                        if (copy.getArrivalTime() < currentTime[0]) {
                            copy.setArrivalTime(currentTime[0]);
                            int adjustedArrival = currentTime[0];
                            for (Process original : table.getItems()) {
                                if (original.getPid() == copy.getPid()) {
                                    original.setArrivalTime(adjustedArrival);
                                    break;
                                }
                            }
                        }
                    }
                }
                workingProcesses.sort(Comparator
                        .comparingInt(Process::getArrivalTime)
                        .thenComparingInt(Process::getPriority)
                        .thenComparingInt(Process::getPid));
            }

            Process selectedProcess = null;
            for (Process process : workingProcesses) {
                if (process.getRemainingTime() > 0 && process.getArrivalTime() <= currentTime[0]) {
                    if (selectedProcess == null
                            || process.getPriority() < selectedProcess.getPriority()
                            || (process.getPriority() == selectedProcess.getPriority()
                            && (process.getArrivalTime() < selectedProcess.getArrivalTime()
                            || (process.getArrivalTime() == selectedProcess.getArrivalTime()
                            && process.getPid() < selectedProcess.getPid())))) {
                        selectedProcess = process;
                    }
                }
            }

            if (selectedProcess == null) {
                boolean finished = true;
                for (Process process : workingProcesses) {
                    if (process.getRemainingTime() > 0) {
                        finished = false;
                        break;
                    }
                }

                if (finished) {
                    Platform.runLater(() -> {
                        _schedulerController.startStaticBtn.setDisable(false);
                        _schedulerController.startLiveBtn.setDisable(false);
                        _schedulerController.liveStopped();
                    });
                    tick.stop();
                } else {
                    currentTime[0]++;
                    _schedulerController.updateLiveTime(currentTime[0]);
                    tick.play();
                }
                return;
            }

            updateGanttBlock(timeline, selectedProcess, currentTime[0]);
            selectedProcess.setRemainingTime(selectedProcess.getRemainingTime() - 1);
            currentTime[0]++;
            _schedulerController.updateLiveTime(currentTime[0]);

            for (Process original : table.getItems()) {
                if (original.getPid() == selectedProcess.getPid()) {
                    original.setRemainingTime(selectedProcess.getRemainingTime());
                    break;
                }
            }
            table.refresh();

            boolean finished = true;
            for (Process process : workingProcesses) {
                if (process.getRemainingTime() > 0) {
                    finished = false;
                    break;
                }
            }

            if (finished) {
                Platform.runLater(() -> {
                    _schedulerController.startStaticBtn.setDisable(false);
                    _schedulerController.startLiveBtn.setDisable(false);
                    _schedulerController.liveStopped();
                });
                tick.stop();
            } else {
                tick.play();
            }
        });

        tick.play();
    }

    private void updateGanttBlock(Timeline timeline, Process process, int currentTime) {
        if (process.getRemainingTime() <= 0) {
            return;
        }

        TaskLine cpuTaskLine = (TaskLine) timeline.getItems().getFirst();
        String processName = String.valueOf(process.getPid());

        TaskItem lastBlock = null;
        for (TaskItem item : cpuTaskLine.getItems()) {
            if (item.getName().equals(processName)) {
                lastBlock = item;
            }
        }

        if (lastBlock != null) {
            int startTime = (int) lastBlock.getStartTime().getEpochSecond();
            int endTime = startTime + (int) lastBlock.getExpectedDuration();
            if (currentTime == endTime) {
                cpuTaskLine.getItems().remove(lastBlock);
                cpuTaskLine.getItems().add(new TaskItem(processName,
                        Instant.ofEpochSecond(startTime), lastBlock.getExpectedDuration() + 1, 0));
                return;
            }
        }

        cpuTaskLine.getItems().add(new TaskItem(processName,
                Instant.ofEpochSecond(currentTime), 1, 0));
    }

    // Round Robin
    public void roundRobin(List<Process> processes, int mode, Timeline timeline, TableView<Process> table) {
        // TODO
    }

}