package capswatch;

import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/*
  Reads Caps Lock state from the OS using a fallback chain:
  sysfs LED (Wayland + X11) → AWT Toolkit → xset (legacy X11).
 */
public class CapsLockDetector {

    // Kernel LED interface: brightness "1" = Caps Lock on
    private static final String SYSFS_LEDS_DIR = "/sys/class/leds";
    private static final String CAPSLOCK_SUFFIX = "capslock";

    private final Path sysfsPath;
    private final String activeStrategy;

    public CapsLockDetector() {
        this.sysfsPath = discoverSysfsPath();
        this.activeStrategy = sysfsPath != null ? "sysfs" : "fallback";
        System.out.println("[CapsWatch] Detection strategy: " + activeStrategy + (sysfsPath != null ? " (" + sysfsPath + ")" : ""));
    }

    // Returns true if Caps Lock is on. Tries each method until one succeeds. 
    public boolean isCapsLockOn() {
        if (sysfsPath != null) {
            Boolean result = detectSysfs();
            if (result != null) return result;
        }
        Boolean awtResult = detectAwtToolkit();
        if (awtResult != null) return awtResult;
        Boolean xsetResult = detectXset();
        return xsetResult != null ? xsetResult : false;
    }

    public String getActiveStrategy() {
        return activeStrategy;
    }

    // Finds e.g. input3::capslock/brightness under /sys/class/leds. 
    private static Path discoverSysfsPath() {
        Path ledsDir = Paths.get(SYSFS_LEDS_DIR);
        if (!Files.isDirectory(ledsDir)) return null;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(ledsDir)) {
            for (Path entry : stream) {
                if (entry.getFileName().toString().endsWith(CAPSLOCK_SUFFIX)) {
                    Path brightness = entry.resolve("brightness");
                    if (Files.isReadable(brightness)) return brightness;
                }
            }
        } catch (IOException e) {
            System.err.println("[CapsWatch] Failed to scan sysfs LEDs: " + e.getMessage());
        }
        return null;
    }

    private Boolean detectSysfs() {
        try {
            String content = Files.readString(sysfsPath).trim();
            return "1".equals(content);
        } catch (IOException e) {
            System.err.println("[CapsWatch] sysfs read failed: " + e.getMessage());
            return null; // fall through to next strategy
        }
    }

    // Native Java key state; may be unsupported on some headless/Wayland setups. 
    private Boolean detectAwtToolkit() {
        try {
            return Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK);
        } catch (UnsupportedOperationException e) {
            return null;
        } catch (Exception e) {
            System.err.println("[CapsWatch] AWT Toolkit detection failed: " + e.getMessage());
            return null;
        }
    }

    // Legacy X11 only — requires xset in PATH. 
    private Boolean detectXset() {
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", "xset q | grep 'Caps Lock'");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            String line;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                line = reader.readLine();
            }
            int exitCode = process.waitFor();
            if (exitCode != 0 || line == null) return null;
            return line.contains("on");
        } catch (IOException | InterruptedException e) {
            System.err.println("[CapsWatch] xset detection failed: " + e.getMessage());
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            return null;
        }
    }
}
