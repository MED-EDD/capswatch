package capswatch;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Handles all UI construction, styling, and visual updates for CapsWatch.
 *
 * <p>This class owns the JavaFX node tree and provides a single
 * {@link #updateState(boolean)} method that the monitor calls (via the FX thread)
 * whenever Caps Lock state changes.</p>
 */
public class CapsWatchUI {

    // ── Window dimensions ──
    private static final double WINDOW_WIDTH = 175;
    private static final double WINDOW_HEIGHT = 55;

    // ── UI components ──
    private Label capsStatusLabel;
    private Label keyboardIconLabel;
    private Label dotIndicator;
    private HBox mainContainer;

    // ── Drag state ──
    private double dragOffsetX;
    private double dragOffsetY;

    // ── State tracking (for animation triggers) ──
    private boolean previousState = false;
    private boolean firstUpdate = true;

    /** Callback to invoke when the close button is pressed. */
    private final Runnable onCloseRequested;

    /**
     * @param onCloseRequested action to run when the user clicks close
     */
    public CapsWatchUI(Runnable onCloseRequested) {
        this.onCloseRequested = onCloseRequested;
    }

    /**
     * Builds the complete scene and attaches it to the given stage.
     *
     * @param stage the primary stage to configure
     * @return the constructed Scene
     */
    public Scene buildScene(Stage stage) {
        buildComponents();
        VBox rootLayout = buildLayout();

        Scene scene = new Scene(rootLayout, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        makeDraggable(scene, stage);
        return scene;
    }

    /**
     * Updates the UI to reflect the current Caps Lock state.
     * Must be called on the JavaFX Application Thread.
     *
     * @param isCapsOn true if Caps Lock is ON
     */
    public void updateState(boolean isCapsOn) {
        String state = isCapsOn ? "on" : "off";
        String opposite = isCapsOn ? "off" : "on";

        capsStatusLabel.setText("CAPS LOCK " + state.toUpperCase());
        swapStyleClass(capsStatusLabel, "status-label-" + opposite, "status-label-" + state);
        swapStyleClass(dotIndicator, "dot-" + opposite, "dot-" + state);
        swapStyleClass(mainContainer, "container-" + opposite, "container-" + state);

        // Play fade animation on state change (but not on the very first update)
        if (!firstUpdate && isCapsOn != previousState) {
            playFadeAnimation();
        }
        previousState = isCapsOn;
        firstUpdate = false;
    }

    // ──────────────────────────────────────────────────────────────
    //  Private: UI construction
    // ──────────────────────────────────────────────────────────────

    private void buildComponents() {
        keyboardIconLabel = new Label("⌨");
        keyboardIconLabel.getStyleClass().add("keyboard-icon");

        dotIndicator = new Label("●");
        dotIndicator.getStyleClass().add("dot-off");

        capsStatusLabel = new Label("CAPS LOCK OFF");
        capsStatusLabel.getStyleClass().add("status-label-off");
    }

    private VBox buildLayout() {
        VBox textArea = new VBox(1);
        textArea.setAlignment(Pos.CENTER_LEFT);
        textArea.getChildren().addAll(capsStatusLabel, dotIndicator);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✕");
        closeButton.getStyleClass().add("close-button");
        closeButton.setOnAction(e -> onCloseRequested.run());

        mainContainer = new HBox(6);
        mainContainer.setAlignment(Pos.CENTER_LEFT);
        mainContainer.setPadding(new Insets(8, 12, 8, 12));
        mainContainer.getStyleClass().add("main-container");
        mainContainer.getChildren().addAll(keyboardIconLabel, textArea, spacer, closeButton);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(15);
        shadow.setColor(Color.rgb(0, 0, 0, 0.5));
        mainContainer.setEffect(shadow);

        VBox root = new VBox(mainContainer);
        root.setPadding(new Insets(5));
        root.setStyle("-fx-background-color: transparent;");
        return root;
    }

    // ──────────────────────────────────────────────────────────────
    //  Private: Interaction
    // ──────────────────────────────────────────────────────────────

    private void makeDraggable(Scene scene, Stage stage) {
        scene.setOnMousePressed(e -> {
            dragOffsetX = e.getSceneX();
            dragOffsetY = e.getSceneY();
        });
        scene.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffsetX);
            stage.setY(e.getScreenY() - dragOffsetY);
        });
    }

    // ──────────────────────────────────────────────────────────────
    //  Private: Animation & styling helpers
    // ──────────────────────────────────────────────────────────────

    private void playFadeAnimation() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), mainContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.4);
        fadeOut.setOnFinished(e -> {
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), mainContainer);
            fadeIn.setFromValue(0.4);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private void swapStyleClass(Node node, String remove, String add) {
        node.getStyleClass().removeAll(remove);
        if (!node.getStyleClass().contains(add)) {
            node.getStyleClass().add(add);
        }
    }
}
