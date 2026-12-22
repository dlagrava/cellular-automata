package cellularautomata.demo;

import cellularautomata.core.BoundaryType;
import cellularautomata.core.ca2d.NeighborhoodFactory;
import cellularautomata.core.ca2d.Setup;
import cellularautomata.display.HppColorMap;
import cellularautomata.examples.HPPTwoChambers;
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
 * HPP two-chamber reversibility demo: diffuse through a tunnel, auto-reverse
 * after a configurable half-length (or Reverse manually), recover the initial
 * state, or perturb one cell to break it.
 */
public class HPPReversibilityApp extends Application {

    private static final int DEFAULT_SIZE = 120;
    private static final int MIN_SIZE = 100;
    private static final int MAX_SIZE = 512;
    private static final int PIXEL_SCALE = 3;
    private static final double DEFAULT_FPS = 30;
    /** Forward half-length before auto-reverse (total evolution ≈ 2× this). */
    private static final int DEFAULT_HALF_STEPS = 200;
    private static final int MIN_HALF_STEPS = 20;
    private static final int MAX_HALF_STEPS = 2000;

    private final AtomicBoolean playing = new AtomicBoolean(false);
    private final AtomicBoolean pendingReverse = new AtomicBoolean(false);
    private final Object caLock = new Object();

    private HPPTwoChambers ca;
    private CanvasExporter exporter;
    private ImageView imageView;
    private Spinner<Integer> sizeSpinner;
    private Spinner<Integer> halfStepsSpinner;
    private Slider speedSlider;
    private Label iterationOverlay;
    private Stage stage;
    private volatile double framesPerSecond = DEFAULT_FPS;
    private volatile int halfSteps = DEFAULT_HALF_STEPS;
    private ScheduledExecutorService loop;
    /** Collision–propagation steps since reset. */
    private int stepCount;
    /** Forward step count at reverse; {@code -1} while still going forward. */
    private int pivotSteps = -1;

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
        Button reverse = new Button("Reverse");
        Button perturb = new Button("Perturb");

        sizeSpinner = new Spinner<>(MIN_SIZE, MAX_SIZE, DEFAULT_SIZE, 10);
        sizeSpinner.setEditable(true);
        sizeSpinner.setPrefWidth(80);

        halfStepsSpinner = new Spinner<>(MIN_HALF_STEPS, MAX_HALF_STEPS, DEFAULT_HALF_STEPS, 20);
        halfStepsSpinner.setEditable(true);
        halfStepsSpinner.setPrefWidth(80);
        halfStepsSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                halfSteps = newVal;
            }
        });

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
        reverse.setOnAction(e -> {
            if (playing.get()) {
                pendingReverse.set(true);
            } else {
                reverseNow();
            }
        });
        perturb.setOnAction(e -> perturbNow());

        sizeSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                resetCa(newVal);
            }
        });

        iterationOverlay = new Label();
        iterationOverlay.setMouseTransparent(true);
        iterationOverlay.setStyle(
                "-fx-text-fill: #F5F5F5;"
                        + "-fx-font-size: 14px;"
                        + "-fx-font-family: monospace;"
                        + "-fx-background-color: rgba(0,0,0,0.55);"
                        + "-fx-padding: 4 8 4 8;"
                        + "-fx-background-radius: 3;");
        updateIterationOverlay();

        HBox controls = new HBox(8,
                play, pause, step, reset, reverse, perturb,
                new Label("Size"), sizeSpinner,
                new Label("Half steps"), halfStepsSpinner,
                new Label("FPS"), speedSlider);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(8));
        HBox.setHgrow(speedSlider, Priority.ALWAYS);

        StackPane canvas = new StackPane(imageView, iterationOverlay);
        StackPane.setAlignment(iterationOverlay, Pos.TOP_LEFT);
        StackPane.setMargin(iterationOverlay, new Insets(8));
        canvas.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);

        StackPane center = new StackPane(canvas);
        center.setPadding(new Insets(8));
        center.setStyle("-fx-background-color: #1a1a1a;");

        BorderPane root = new BorderPane();
        root.setTop(controls);
        root.setCenter(center);

        resetCa(DEFAULT_SIZE);
        startLoop();

        stage.setTitle("HPP Reversibility");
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
            Thread t = new Thread(r, "hpp-reversibility-evolution");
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
            if (pendingReverse.compareAndSet(true, false)) {
                applyReverse();
            } else {
                ca.collisionAndPropagation();
                stepCount++;
                // Auto-reverse once after the forward half so more diffusion is visible.
                if (pivotSteps < 0 && stepCount >= halfSteps) {
                    applyReverse();
                }
            }
            Platform.runLater(this::refreshView);
        }
    }

    private void reverseNow() {
        synchronized (caLock) {
            if (ca == null) {
                return;
            }
            applyReverse();
            refreshView();
        }
    }

    private void applyReverse() {
        ca.reverse();
        pivotSteps = stepCount;
    }

    private void perturbNow() {
        synchronized (caLock) {
            if (ca == null) {
                return;
            }
            ca.addParticle();
            refreshView();
        }
    }

    private void refreshView() {
        String text;
        synchronized (caLock) {
            if (ca != null && exporter != null) {
                ca.exportValues(exporter);
            }
            text = iterationText();
        }
        if (iterationOverlay != null) {
            iterationOverlay.setText(text);
        }
    }

    private void updateIterationOverlay() {
        if (iterationOverlay == null) {
            return;
        }
        synchronized (caLock) {
            iterationOverlay.setText(iterationText());
        }
    }

    private String iterationText() {
        if (pivotSteps < 0) {
            return "it = " + stepCount;
        }
        return "it = " + pivotSteps + " + " + (stepCount - pivotSteps) + " (reverting)";
    }

    private void resetCa(int size) {
        playing.set(false);
        pendingReverse.set(false);
        stepCount = 0;
        pivotSteps = -1;
        synchronized (caLock) {
            Setup setup = new Setup(
                    BoundaryType.PERIODIC,
                    NeighborhoodFactory.NeighborhoodType.VONNEUMANN,
                    size, size);
            ca = new HPPTwoChambers(size, size, setup);
            exporter = new CanvasExporter(size, size, HppColorMap.create(), PIXEL_SCALE);
            ca.exportValues(exporter);
            imageView.setImage(exporter.getImage());
        }
        updateIterationOverlay();
        if (stage != null && stage.isShowing()) {
            stage.sizeToScene();
        }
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
