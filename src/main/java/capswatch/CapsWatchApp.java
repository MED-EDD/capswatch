package capswatch;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class CapsWatchApp extends Application {

    private Label capsStatusLabel;
    private Label keyboardIconLabel;
    private Label dotIndicator;
    private HBox mainContainer;
    private Timeline capsCheckTimer;
    private boolean previousCapsState = false;
    private double dragOffsetX, dragOffsetY;

    @Override
    public void start(Stage primaryStage) {
        buildUI();
        VBox rootLayout = buildLayout(primaryStage);

        Scene scene = new Scene(rootLayout, 140, 45);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("CapsWatch");
        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.setAlwaysOnTop(true);
        primaryStage.setX(1100);
        primaryStage.setY(50);

        makeDraggable(scene, primaryStage);
        startCapsLockChecker();
        primaryStage.show();
    }

    private void buildUI() {
        keyboardIconLabel = new Label("⌨");
        keyboardIconLabel.setStyle("-fx-font-size: 13px;");
        keyboardIconLabel.getStyleClass().add("keyboard-icon");

        dotIndicator = new Label("●");
        dotIndicator.setStyle("-fx-font-size: 5px;");
        dotIndicator.getStyleClass().add("dot-off");

        capsStatusLabel = new Label("CAPS LOCK OFF");
        capsStatusLabel.getStyleClass().add("status-label-off");
    }

    private VBox buildLayout(Stage stage) {
        VBox textArea = new VBox(1);
        textArea.setAlignment(Pos.CENTER_LEFT);
        textArea.getChildren().addAll(capsStatusLabel, dotIndicator);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✕");
        closeButton.getStyleClass().add("close-button");
        closeButton.setOnAction(e -> {
            if (capsCheckTimer != null)
                capsCheckTimer.stop();
            Platform.exit();
        });

        mainContainer = new HBox(6);
        mainContainer.setAlignment(Pos.CENTER_LEFT);
        mainContainer.setPadding(new Insets(7, 10, 7, 10));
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

    private void startCapsLockChecker() {
        capsCheckTimer = new Timeline(new KeyFrame(Duration.millis(200), e -> checkCapsLock()));
        capsCheckTimer.setCycleCount(Timeline.INDEFINITE);
        capsCheckTimer.play();
        checkCapsLock();
    }

    private void checkCapsLock() {
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", "xset q | grep 'Caps Lock'");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            boolean isCapsOn = line != null && line.contains("on");
            Platform.runLater(() -> updateUI(isCapsOn));
            process.waitFor();
            reader.close();
        } catch (IOException | InterruptedException e) {
            System.err.println("Error checking Caps Lock: " + e.getMessage());
        }
    }

    private void updateUI(boolean isCapsOn) {
        String state = isCapsOn ? "on" : "off";
        String opposite = isCapsOn ? "off" : "on";

        capsStatusLabel.setText("CAPS LOCK " + state.toUpperCase());
        swapStyleClass(capsStatusLabel, "status-label-" + opposite, "status-label-" + state);
        swapStyleClass(dotIndicator, "dot-" + opposite, "dot-" + state);
        swapStyleClass(mainContainer, "container-" + opposite, "container-" + state);

        if (isCapsOn != previousCapsState) {
            playFadeAnimation();
            previousCapsState = isCapsOn;
        }
    }

    private void swapStyleClass(javafx.scene.Node node, String remove, String add) {
        node.getStyleClass().removeAll(remove);
        if (!node.getStyleClass().contains(add)) {
            node.getStyleClass().add(add);
        }
    }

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

    @Override
    public void stop() {
        if (capsCheckTimer != null)
            capsCheckTimer.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
