package cpuscheduler;

import eu.dariolucia.jfx.timeline.model.TaskItem;
import eu.dariolucia.jfx.timeline.model.TaskLine;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import eu.dariolucia.jfx.timeline.Timeline;
import java.time.Instant;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;


public class SchedulerController {

    Algorithms algorithms;

    @FXML private ComboBox<String> schedulerComboBox;
    @FXML private TableView<Process> processTable;
    @FXML private TableColumn<Process, Integer> pidColumn;
    @FXML private TableColumn<Process, Integer> arrivalColumn;
    @FXML private TableColumn<Process, Integer> burstColumn;
    @FXML private TableColumn<Process, Integer> priorityColumn;
    @FXML private TableColumn<Process, Integer> remainingColumn;
    @FXML private AnchorPane ganttContainer;
    @FXML private TextField pidInput;
    @FXML private TextField arrivalInput;
    @FXML private TextField burstInput;
    @FXML private TextField priorityInput;
    @FXML Button startStaticBtn;
    @FXML Button startLiveBtn;
    @FXML private Button addProcessBtn;
    @FXML private Button clearTableBtn;

    //Data Fields
    private boolean isLiveRunning = false;
    private int currentTime = 0;

    private Timeline timeline;  // Add at top with other fields

    @FXML
    public void initialize() {

        algorithms = new Algorithms(this);

        schedulerComboBox.getItems().addAll(
                "FCFS",
                "SJF (Non-Preemptive)",
                "SJF (Preemptive)",
                "Priority (Non-Preemptive)",
                "Priority (Preemptive)",
                "Round Robin"
        );
        schedulerComboBox.setValue("FCFS");

        // TableColumn setup
        pidColumn.setCellValueFactory(new PropertyValueFactory<>("pid"));
        arrivalColumn.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));
        burstColumn.setCellValueFactory(new PropertyValueFactory<>("burstTime"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        remainingColumn.setCellValueFactory(new PropertyValueFactory<>("remainingTime"));


        startStaticBtn.setOnAction(e -> runStatic());
        startLiveBtn.setOnAction(e -> runLive());
        addProcessBtn.setOnAction(e -> addProcess());
        clearTableBtn.setOnAction(e -> {clearTable();});

        // code for the disabling of priority text box based on chosen algorithm
        schedulerComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isPriority = (newVal != null) && (newVal.startsWith("Priority"));
            priorityInput.setDisable(!isPriority);
            priorityColumn.setVisible(isPriority);
        });

        // gantt chart code goes here
        timeline = new Timeline();

        // Start at 0, show up to 500 seconds, view 100 seconds at a time
        Instant zero = Instant.EPOCH;
        timeline.setMinTime(zero);
        timeline.setMaxTime(zero.plusSeconds(150));
        timeline.setViewPortStart(zero);
        timeline.setViewPortDuration(150);

        TaskLine cpuTaskLine = new TaskLine("CPU", "Processes");

        timeline.getItems().add(cpuTaskLine);

        // Make timeline fill the AnchorPane
        timeline.prefWidthProperty().bind(ganttContainer.widthProperty());
        timeline.prefHeightProperty().bind(ganttContainer.heightProperty());

        ganttContainer.getChildren().add(timeline);



        // Initial state
        priorityInput.setDisable(true);
        priorityColumn.setVisible(false);

        // set initial id in process id
        pidInput.setText("1");


        // only allow numbers as input
        // Restrict arrival, burst, priority to numbers only

        pidInput.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                pidInput.setText(old);
            }
        });

        arrivalInput.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                arrivalInput.setText(old);
            }
        });

        burstInput.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                burstInput.setText(old);
            }
        });

        priorityInput.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                priorityInput.setText(old);
            }
        });
    }

    @FXML
    private void clearTable() {
        processTable.getItems().clear();
        // Reset PID counter if you want
        pidInput.setText("1");
        // Clear Gantt chart
        TaskLine cpuTaskLine = (TaskLine) timeline.getItems().get(0);
        cpuTaskLine.getItems().clear();

        // TODO: Kill live process somehow here as well
    }

    private void addProcess() {
        // 1. Get values
        String pid = pidInput.getText();
        int pidInt = Integer.parseInt(pid);
        String arrivalText = arrivalInput.getText();
        String burstText = burstInput.getText();
        String priorityText = priorityInput.getText();



        // 2. Validate
        if (pid.isEmpty() || burstText.isEmpty()) {
            showAlert("PID and Burst Time required");
            return;
        }



        for (Process p : processTable.getItems()) {
            if (p.getPid() == pidInt) {
                showAlert("PID already exists: " + pid);
                return;
            }
        }

        // 3. Parse (with defaults)
        int arrival;
        if (isLiveRunning) {
            arrival = currentTime;
        } else if (arrivalText.isEmpty()) {
            arrival = 0;
        } else {
            arrival = Integer.parseInt(arrivalText);
        }

        int burst = Integer.parseInt(burstText);
        int priority = priorityText.isEmpty() ? 0 : Integer.parseInt(priorityText);


        // 4. Create and add
        Process p = new Process(pidInt, arrival, burst, priority);
        processTable.getItems().add(p);

        //increment to next pid value
        pidInt++;

        // 5. Clear fields
        pidInput.setText(String.valueOf(pidInt));
        if (!isLiveRunning) {
            arrivalInput.clear();
        }
        burstInput.clear();
        priorityInput.clear();
    }


    private void runStatic() {
        liveStopped();
        String selected = schedulerComboBox.getValue();
        switch (selected) {
            case "FCFS" -> algorithms.fcfs(0, processTable, timeline, this);
            case "SJF (Non-Preemptive)" -> {

            }
            case "SJF (Preemptive)" -> {

            }
            case "Priority (Non-Preemptive)" -> {

            }
            case "Priority (Preemptive)" -> algorithms.priorityPreemptive(processTable.getItems(), 0, timeline, processTable);
            case "Round Robin" -> {

            }
        }
    }

    private void runLive() {
        liveStarted();
        startStaticBtn.setDisable(true);
        startLiveBtn.setDisable(true);

        String selected = schedulerComboBox.getValue();
        switch (selected) {
            case "FCFS" -> algorithms.fcfs(1, processTable, timeline, this);
            case "SJF (Non-Preemptive)" -> {

            }
            case "SJF (Preemptive)" -> {

            }
            case "Priority (Non-Preemptive)" -> {

            }
            case "Priority (Preemptive)" -> algorithms.priorityPreemptive(processTable.getItems(), 1, timeline, processTable);
            case "Round Robin" -> {

            }
        }

    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // gantt chart methods

    // it doesn't wait any time
    // wait before calling it or during calling it i don't know any more just
    void updateGanttBlock(Process process, int currentTime) {
        // Don't update if process is done
        if (process.getRemainingTime() <= 0) {
            return;
        }

        TaskLine cpuTaskLine = (TaskLine) timeline.getItems().get(0);
        // Find existing block
        TaskItem existingBlock = null;
        for (TaskItem item : cpuTaskLine.getItems()) {
            if (item.getName().equals(String.valueOf(process.getPid()))) {
                existingBlock = item;
                break;
            }
        }

        if (existingBlock != null) {
            // Calculate duration so far
            int startTime = (int)existingBlock.getStartTime().getEpochSecond();
            int elapsed = currentTime - startTime;
            int newDuration = elapsed + 1;  // +1 for current second

            cpuTaskLine.getItems().remove(existingBlock);
            cpuTaskLine.getItems().add(new TaskItem(String.valueOf(process.getPid()),
                    Instant.ofEpochSecond(startTime), newDuration, 0));
        } else {
            // First time - start tracking
            cpuTaskLine.getItems().add(new TaskItem(String.valueOf(process.getPid()),
                    Instant.ofEpochSecond(currentTime), 1, 0));
        }
    }

    void addFullBlock(String processName, int startTime, int duration) {
        TaskLine cpuTaskLine = (TaskLine) timeline.getItems().get(0);
        cpuTaskLine.getItems().add(new TaskItem(processName, Instant.ofEpochSecond(startTime), duration, 0));
    }

    void updateLiveTime(int time) {
        currentTime = time;
        if (isLiveRunning) {
            arrivalInput.setText(String.valueOf(time));
        }
    }

    void liveStarted() {
        isLiveRunning = true;
        updateLiveTime(0);
        arrivalInput.setDisable(true);
    }

    void liveStopped() {
        isLiveRunning = false;
        currentTime = 0;
        arrivalInput.setDisable(false);
        arrivalInput.clear();
    }

}



// some test code to wait a second every update
// Use PauseTransition to wait 1 second between calls
//        PauseTransition pause = new PauseTransition(Duration.seconds(1));
//        pause.setOnFinished(e -> {
//            updateGanttBlock(testProcess, currentTime);
//            currentTime++;
//
//            if (currentTime <= testProcess.getBurstTime()) {
//                pause.play(); // Repeat
//            }
//        });
//        pause.play();