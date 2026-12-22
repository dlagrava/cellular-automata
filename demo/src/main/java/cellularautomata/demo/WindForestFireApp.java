package cellularautomata.demo;

import cellularautomata.core.BoundaryType;
import cellularautomata.core.ca2d.Setup;
import cellularautomata.display.IndexedColorMap;
import cellularautomata.examples.windforestfire.WindForestFire;
import cellularautomata.examples.windforestfire.WindNeighborhood;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * WindForestFire-only JavaFX shell: play / pause / step / reset with live wind.
 */
public class WindForestFireApp extends Application {

    private static final int DEFAULT_SIZE = 120;
    private static final int MIN_SIZE = 100;
    private static final int MAX_SIZE = 512;
    private static final int PIXEL_SCALE = 3;
    private static final double DEFAULT_FPS = 20;
    private static final double DEFAULT_WIND_ANGLE = 0.0;
    private static final double DEFAULT_WIND_SPEED = 0.75;

    private static final IndexedColorMap COLORS = new IndexedColorMap(
            0x2B2118, 0x2E7D32, 0xE65100);

    private final AtomicBoolean playing = new AtomicBoolean(false);
    private final Object caLock = new Object();

    private WindNeighborhood windNeighborhood;
    private WindForestFire ca;
    private CanvasExporter exporter;
    private ImageView imageView;
    private Spinner<Integer> sizeSpinner;
    private Slider windAngleSlider;
    private Slider windSpeedSlider;
    private Slider speedSlider;
    private Stage stage;
    private volatile double framesPerSecond = DEFAULT_FPS;
    private ScheduledExecutorService loop;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setSmooth(false);

        Button play = new Button("Play");
        Button pause = new Button("Pause");
        Button step = new Button("Step");
        Button reset = new Button("Reset");

        sizeSpinner = new Spinner<>(MIN_SIZE, MAX_SIZE, DEFAULT_SIZE, 10);
        sizeSpinner.setEditable(true);
        sizeSpinner.setPrefWidth(80);

        windAngleSlider = new Slider(0, 360, DEFAULT_WIND_ANGLE);
        windAngleSlider.setShowTickLabels(true);
        windAngleSlider.setShowTickMarks(true);
        windAngleSlider.setMajorTickUnit(90);
        windAngleSlider.setPrefWidth(140);
        windAngleSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                applyWindLive());

        windSpeedSlider = new Slider(0, WindNeighborhood.MAX_SPEED, DEFAULT_WIND_SPEED);
        windSpeedSlider.setShowTickLabels(true);
        windSpeedSlider.setShowTickMarks(true);
        windSpeedSlider.setMajorTickUnit(0.5);
        windSpeedSlider.setPrefWidth(120);
        windSpeedSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                applyWindLive());

        speedSlider = new Slider(1, 60, DEFAULT_FPS);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(20);
        speedSlider.setPrefWidth(140);
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                framesPerSecond = newVal.doubleValue());

        play.setOnAction(e -> playing.set(true));
        pause.setOnAction(e -> playing.set(false));
        step.setOnAction(e -> {
            playing.set(false);
            runStep();
        });
        reset.setOnAction(e -> resetCa(sizeSpinner.getValue()));

        sizeSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                resetCa(newVal);
            }
        });

        HBox controls = new HBox(8,
                play, pause, step, reset,
                new Label("Size"), sizeSpinner,
                new Label("Wind°"), windAngleSlider,
                new Label("Wind"), windSpeedSlider,
                new Label("FPS"), speedSlider);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(8));
        HBox.setHgrow(speedSlider, Priority.ALWAYS);

        StackPane center = new StackPane(imageView);
        center.setPadding(new Insets(8));
        center.setStyle("-fx-background-color: #1a1a1a;");

        BorderPane root = new BorderPane();
        root.setTop(controls);
        root.setCenter(center);

        resetCa(DEFAULT_SIZE);
        startLoop();

        stage.setTitle("WindForestFire");
        stage.setScene(new Scene(root));
        stage.setOnCloseRequest(e -> shutdown());
        stage.show();
        stage.sizeToScene();
    }

    @Override
    public void stop() {
        shutdown();
    }

    private void startLoop() {
        loop = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "wind-forest-fire-evolution");
            t.setDaemon(true);
            return t;
        });
        loop.scheduleWithFixedDelay(this::tick, 0, 5, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        if (!playing.get()) {
            return;
        }
        long periodMs = Math.max(1, Math.round(1000.0 / framesPerSecond));
        long started = System.nanoTime();
        runStep();
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        long sleep = periodMs - elapsedMs;
        if (sleep > 0) {
            try {
                Thread.sleep(sleep);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void runStep() {
        synchronized (caLock) {
            if (ca == null) {
                return;
            }
            ca.collisionAndPropagation();
            Platform.runLater(this::exportToView);
        }
    }

    private void exportToView() {
        synchronized (caLock) {
            if (ca != null && exporter != null) {
                ca.exportValues(exporter);
            }
        }
    }

    private void applyWindLive() {
        synchronized (caLock) {
            if (windNeighborhood == null) {
                return;
            }
            windNeighborhood.setWind(
                    windAngleSlider.getValue(),
                    windSpeedSlider.getValue());
        }
        updateTitle();
    }

    private void resetCa(int size) {
        playing.set(false);
        double angle = windAngleSlider.getValue();
        double windSpeed = windSpeedSlider.getValue();
        synchronized (caLock) {
            windNeighborhood = new WindNeighborhood(angle, windSpeed);
            Setup setup = new Setup(
                    BoundaryType.PERIODIC,
                    windNeighborhood,
                    size, size);
            ca = new WindForestFire(size, size, setup, windNeighborhood);
            exporter = new CanvasExporter(size, size, COLORS, PIXEL_SCALE);
            ca.exportValues(exporter);
            imageView.setImage(exporter.getImage());
        }
        updateTitle();
        if (stage != null && stage.isShowing()) {
            stage.sizeToScene();
        }
    }

    private void updateTitle() {
        if (stage == null) {
            return;
        }
        stage.setTitle(String.format(
                "WindForestFire — wind %.0f° @ %.2f",
                windAngleSlider.getValue(),
                windSpeedSlider.getValue()));
    }

    private void shutdown() {
        playing.set(false);
        if (loop != null) {
            loop.shutdownNow();
            loop = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
