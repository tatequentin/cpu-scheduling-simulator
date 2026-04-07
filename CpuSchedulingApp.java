import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class CpuSchedulingApp extends Application {

    private TextArea processInputArea;
    private TextArea metricsOutputArea;
    private HBox ganttChartBox;
    private ComboBox<String> algorithmPicker;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("CPU Scheduling Simulator - Tate York");

        // Top here
        Label titleLabel = new Label("CPU Scheduling Simulator");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox topBox = new VBox(5, titleLabel, new Label(
                "Enter processes as: pid,arrival,burst,priority (one per line)."));
        topBox.setPadding(new Insets(10));

        // Left: input area with some sample data, all processes will use this same sample data too !
        processInputArea = new TextArea();
        processInputArea.setPromptText("Example:\n1,0,5,2\n2,1,3,1\n3,2,8,3");
        processInputArea.setText(
                "1,0,5,2\n" +
                        "2,1,3,1\n" +
                        "3,2,8,3\n" +
                        "4,3,6,2"
        );
        processInputArea.setPrefColumnCount(25);
        processInputArea.setPrefRowCount(10);

        VBox inputBox = new VBox(5, new Label("Process List:"), processInputArea);
        inputBox.setPadding(new Insets(10));
        inputBox.setPrefWidth(260);

        // Center: Gantt chart view, just make sure to scroll over if you're not maximizing the window
        ganttChartBox = new HBox(3);
        ganttChartBox.setPadding(new Insets(10));
        ganttChartBox.setAlignment(Pos.CENTER_LEFT);
        ganttChartBox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1px;");
        ScrollPane ganttScroll = new ScrollPane(ganttChartBox);
        ganttScroll.setFitToHeight(true);
        ganttScroll.setFitToWidth(false);


        VBox centerBox = new VBox(5, new Label("Gantt Chart:"), ganttScroll);
        centerBox.setPadding(new Insets(10));

        // Right: metrics text area, just to show how everything is working for the viewer !
        metricsOutputArea = new TextArea();
        metricsOutputArea.setEditable(false);
        metricsOutputArea.setPrefRowCount(15);
        VBox metricsBox = new VBox(5, new Label("Metrics / Comparison:"), metricsOutputArea);
        metricsBox.setPadding(new Insets(10));
        metricsBox.setPrefWidth(300);

        // we also needed an algorithm picker and a run button for user interface ease of course
        algorithmPicker = new ComboBox<>();
        algorithmPicker.getItems().addAll(
                "FCFS",
                "SJF (non-preemptive)",
                "Priority (non-preemptive)",
                "Round Robin (q=2)"
        );
        algorithmPicker.getSelectionModel().selectFirst();

        Button runButton = new Button("Run Schedulers");
        runButton.setOnAction(e -> runSimulation());

        Button clearButton = new Button("Clear Output");
        clearButton.setOnAction(e -> {
            ganttChartBox.getChildren().clear();
            metricsOutputArea.clear();
        });

        HBox controlRow = new HBox(10,
                new Label("Show Gantt for:"), algorithmPicker,
                runButton, clearButton
        );
        controlRow.setPadding(new Insets(10));
        controlRow.setAlignment(Pos.CENTER_LEFT);

        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setLeft(inputBox);
        root.setCenter(centerBox);
        root.setRight(metricsBox);
        root.setBottom(controlRow);

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void runSimulation() {
        List<ProcessJob> jobs;
        try {
            jobs = parseProcessesFromText();
        } catch (IllegalArgumentException ex) {
            showAlert("Input Error", ex.getMessage());
            return;
        }

        if (jobs.isEmpty()) {
            showAlert("Input Error", "Please enter at least one process.");
            return;
        }

        // We run all four algorithms, but only display the gantt for one
        var fcfsResult = CpuSchedulingAlgorithms.runFcfs(jobs);
        var sjfResult = CpuSchedulingAlgorithms.runSjf(jobs);
        var priorityResult = CpuSchedulingAlgorithms.runPriority(jobs);
        var rrResult = CpuSchedulingAlgorithms.runRoundRobin(jobs, 2);

        // then we fill the metrics text area
        StringBuilder sb = new StringBuilder();
        appendMetrics(sb, fcfsResult);
        appendMetrics(sb, sjfResult);
        appendMetrics(sb, priorityResult);
        appendMetrics(sb, rrResult);
        metricsOutputArea.setText(sb.toString());

        // and show the user selected algorithm's Gantt chart in the middle ! (best part in my opinion)
        String selected = algorithmPicker.getSelectionModel().getSelectedItem();
        SchedulerResult chosenResult;

        if (selected.startsWith("FCFS")) {
            chosenResult = fcfsResult;
        } else if (selected.startsWith("SJF")) {
            chosenResult = sjfResult;
        } else if (selected.startsWith("Priority")) {
            chosenResult = priorityResult;
        } else {
            chosenResult = rrResult;
        }

        drawGanttChart(chosenResult);
    }

    private List<ProcessJob> parseProcessesFromText() {
        List<ProcessJob> jobs = new ArrayList<>();
        String[] lines = processInputArea.getText().split("\\r?\\n");

        int lineNumber = 0;
        for (String rawLine : lines) {
            lineNumber++;
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length != 4) {
                throw new IllegalArgumentException(
                        "Line " + lineNumber + " should look like: pid,arrival,burst,priority");
            }

            try {
                int pid = Integer.parseInt(parts[0].trim());
                int arr = Integer.parseInt(parts[1].trim());
                int burst = Integer.parseInt(parts[2].trim());
                int prio = Integer.parseInt(parts[3].trim());

                jobs.add(new ProcessJob(pid, arr, burst, prio));
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException(
                        "Line " + lineNumber + " has non-integer values. Please fix it.");
            }
        }

        return jobs;
    }

    private void appendMetrics(StringBuilder sb, SchedulerResult result) {
        sb.append("=== ").append(result.getAlgorithmName()).append(" ===\n");
        sb.append("Average waiting time: ")
                .append(String.format("%.2f", result.getAvgWaiting()))
                .append("\n");
        sb.append("Average turnaround time: ")
                .append(String.format("%.2f", result.getAvgTurnaround()))
                .append("\n");

        sb.append("Per-process details:\n");
        for (Integer pid : result.getWaitingTimes().keySet()) {
            int wait = result.getWaitingTimes().get(pid);
            int tat = result.getTurnaroundTimes().get(pid);
            sb.append("  P").append(pid)
                    .append(" -> wait=").append(wait)
                    .append(", turn=").append(tat)
                    .append("\n");
        }
        sb.append("\n");
    }

    private void drawGanttChart(SchedulerResult result) {
        ganttChartBox.getChildren().clear();

        for (ScheduledSlice slice : result.getSlices()) {
            ProcessJob job = slice.getJob();
            int start = slice.getStartTime();
            int end = slice.getEndTime();
            int width = (end - start) * 40 + 20;


            VBox block = new VBox();
            block.setAlignment(Pos.CENTER);
            block.setMinWidth(width);
            block.setMaxWidth(width);
            block.setPrefHeight(60);
            block.setSpacing(2);


            Label jobLabel = new Label("P" + job.getPid());
            Label timeLabel = new Label(start + " - " + end);

            block.getChildren().addAll(jobLabel, timeLabel);
            block.setStyle("-fx-border-color: black; -fx-border-width: 1px; -fx-padding: 3px;");

            ganttChartBox.getChildren().add(block);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
