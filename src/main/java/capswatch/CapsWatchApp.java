package capswatch;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * CapsWatch — A real-time Caps Lock indicator for Linux.
 *
 * <p>This is the application entry point. It wires together three components:</p>
 * <ul>
 *   <li>{@link CapsLockDetector} — OS-level detection (sysfs → AWT → xset)</li>
 *   <li>{@link CapsLockMonitor} — Background polling with change detection</li>
 *   <li>{@link CapsWatchUI} — Floating overlay UI with animations</li>
 * </ul>
 *
 * <p>The monitor runs on a dedicated background thread and dispatches UI
 * updates to the JavaFX Application Thread via {@link Platform#runLater}.</p>
 */
public class CapsWatchApp extends Application {

    private CapsLockMonitor monitor;

    @Override
    public void start(Stage primaryStage) {
        // 1. Build the UI
        CapsWatchUI ui = new CapsWatchUI(() -> {
            // Close button handler: stop monitor, then exit
            if (monitor != null) monitor.stop();
            Platform.exit();
        });

        Scene scene = ui.buildScene(primaryStage);

        // 2. Configure the stage as a floating, always-on-top overlay
        primaryStage.setScene(scene);
        primaryStage.setTitle("CapsWatch");
        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.setAlwaysOnTop(true);
        primaryStage.setX(1100);
        primaryStage.setY(50);

        // 3. Create the detection and monitoring pipeline
        CapsLockDetector detector = new CapsLockDetector();
        monitor = new CapsLockMonitor(detector, ui::updateState);

        // 4. Start monitoring and show the window
        monitor.start();
        monitor.forceUpdate(); // Set initial UI state immediately
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Called by JavaFX on application exit (Platform.exit() or window close)
        if (monitor != null) {
            monitor.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
