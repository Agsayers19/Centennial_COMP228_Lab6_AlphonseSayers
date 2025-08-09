package ca.centennial.comp228.lab6.alphonsesayers;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MainApp extends Application {

    private final TextArea output = new TextArea();
    private final LottoResultDao dao = new LottoResultDao();

    // run cap required by the lab
    private int runCounter = 0;
    private static final int MAX_RUNS = 5;

    // UI controls for the “Quick Pick Lotto” panel
    private Spinner<Integer> minSpin;
    private Spinner<Integer> maxSpin;
    private Spinner<Integer> qtySpin;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Lab6 Lotto — SecureRandom • Threads • MySQL");

        // --------- Top control row (buttons)
        Button runBtn  = new Button("Generate Lotto Numbers");
        runBtn.setOnAction(e -> runLotto());

        Button loadBtn = new Button("Load DB History");
        loadBtn.setOnAction(e -> loadHistory());

        HBox buttons = new HBox(10, runBtn, loadBtn);
        buttons.setPadding(new Insets(10));
        buttons.setAlignment(Pos.CENTER);

        // --------- “Quick Pick Lotto” inputs (like screenshot)
        minSpin = new Spinner<>(0, 100, 1);
        maxSpin = new Spinner<>(0, 100, 42);
        qtySpin = new Spinner<>(1, 100, 6);

        minSpin.setEditable(true);
        maxSpin.setEditable(true);
        qtySpin.setEditable(true);

        GridPane quickPick = new GridPane();
        quickPick.setPadding(new Insets(10));
        quickPick.setHgap(12);
        quickPick.setVgap(10);

        Label title = new Label("Quick Pick Lotto:");
        title.setStyle("-fx-font-weight: bold;");

        quickPick.add(title,                0, 0, 2, 1);
        quickPick.add(new Label("Minimum number:"), 0, 1); quickPick.add(minSpin, 1, 1);
        quickPick.add(new Label("Maximum number:"), 0, 2); quickPick.add(maxSpin, 1, 2);
        quickPick.add(new Label("Quantity of balls:"), 0, 3); quickPick.add(qtySpin, 1, 3);

        // --------- Output area
        output.setEditable(false);
        output.setWrapText(true);
        output.setPrefRowCount(14);

        // Layout
        BorderPane root = new BorderPane();
        root.setTop(buttons);
        root.setCenter(output);
        root.setLeft(quickPick);
        BorderPane.setMargin(quickPick, new Insets(10, 0, 10, 10));
        BorderPane.setMargin(output, new Insets(10));

        stage.setScene(new Scene(root, 820, 480));
        stage.show();

        // Init schema once UI is ready
        dao.initSchema();
    }

    private void runLotto() {
        if (runCounter >= MAX_RUNS) {
            info("Max runs reached (" + MAX_RUNS + "). Restart the app to run again.");
            return;
        }

        // read and validate inputs
        int min = minSpin.getValue();
        int max = maxSpin.getValue();
        int count = qtySpin.getValue();

        if (min < 0 || max > 100) {
            error("Numbers must be within 0–100.");
            return;
        }
        if (min > max) {
            error("Minimum cannot be greater than Maximum.");
            return;
        }
        if (count <= 0) {
            error("Quantity of balls must be at least 1.");
            return;
        }
        if (count > (max - min + 1)) {
            error("Quantity of balls cannot exceed the size of the range.");
            return;
        }

        int runNumber = ++runCounter;

        Task<LottoResult> task = new LottoTask(runNumber, min, max, count);
        task.setOnSucceeded(ev -> {
            LottoResult result = task.getValue();
            dao.insert(result);        // store in DB
            showLikeSpec(result);      // show formatted like the screenshot
        });
        task.setOnFailed(ev -> {
            Throwable ex = task.getException();
            error("Run failed: " + (ex != null ? ex.getMessage() : "Unknown error"));
        });

        Thread t = new Thread(task, "LottoRun-" + runNumber);
        t.setDaemon(true);
        t.start();
    }

    /** Show the latest result formatted as the lab’s example. */
    private void showLikeSpec(LottoResult result) {
        // 12, 20, 22, 23, 28, 42 (comma-separated, sorted already by the task)
        String numbersCsv = result.getNumbers().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        List<String> lines = new ArrayList<>();
        lines.add("Your lotto numbers are:");
        lines.add(numbersCsv);

        output.clear();
        output.setText(String.join(System.lineSeparator(), lines));
    }

    /** Keep the “Load DB History” button as-is (nice for the demo/video). */
    private void loadHistory() {
        List<LottoResult> history = dao.findAll();
        if (history.isEmpty()) {
            info("No results in DB yet.");
            return;
        }
        List<String> lines = new ArrayList<>();
        for (LottoResult r : history) {
            String csv = r.getNumbers().stream().map(String::valueOf).collect(Collectors.joining(", "));
            lines.add(String.format("DB #%d (run %d @ %s): %s",
                    r.getId(), r.getRunNumber(), r.getCreatedAt(), csv));
        }
        output.clear();
        output.setText(String.join(System.lineSeparator(), lines));
    }

    private void info(String m)  { Platform.runLater(() -> new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait()); }
    private void error(String m) { Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,       m, ButtonType.OK).showAndWait()); }

    public static void main(String[] args) { launch(args); }
}
