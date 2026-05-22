package capswatch;

import javafx.application.Application;

/**
 * Entry point for the fat JAR ({@code java -jar}).
 * Must not extend {@link Application} — JavaFX rejects that as the manifest Main-Class.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(CapsWatchApp.class, args);
    }
}
