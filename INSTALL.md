# Installation & Execution Guide

To run *CapsWatch*, you need to set up your Linux environment with Java and Maven. Follow these steps carefully.
---
# 1. Required Software

#  Java 17 Development Kit (JDK)
The application is built using Java 17. You must have the `JDK` installed (not just the `JRE`).

*Ubuntu / Debian*: `sudo apt install openjdk-17-jdk`
*Fedora*: `sudo dnf install java-17-openjdk-devel`
*Arch Linux*: `sudo pacman -S jdk17-openjdk`

*Verify with:* `java -version`

# Apache Maven
Maven is used to manage dependencies (like `JavaFX`) and build the project.

*Ubuntu / Debian*: `sudo apt install maven`
*Fedora*: `sudo dnf install maven`
*Arch Linux*: `sudo pacman -S maven`

*Verify with:* `mvn -version`

# JavaFX
*Note:* You do **not** need to install `JavaFX` manually on your system. This project is configured to download the necessary `JavaFX` libraries automatically via Maven when you run the app.
---
# 2. System Dependencies (Linux Only)

CapsWatch uses an advanced multi-strategy detection engine to monitor Caps Lock globally across your system:

1. **Kernel sysfs LED (Primary)**: Reads `/sys/class/leds/input*::capslock/brightness`. This works universally across both **Wayland** and **X11** without any external dependencies or process overhead.
2. **AWT Toolkit (Fallback)**: Native Java key state detection.
3. **xset (Legacy Fallback)**: Uses the `xset` utility for older X11 environments.

*To check if xset is available (for legacy fallback):*
```terminal
xset q | grep "Caps Lock"
```
If you get an error on older X11 systems, you may need to install `x11-xserver-utils` (Ubuntu/Debian).

---
# 3. Execution Steps

You can run CapsWatch either directly via Maven during development, or as a standalone compiled JAR file for daily use.

### Method A: Run via Maven (For Development)

Navigate to the project root folder (`capswatch`) and run:
```terminal
mvn javafx:run
```
Maven will automatically compile the code and launch the application.

### Method B: Build and Run a Standalone JAR (For Daily Use)

If you want to run CapsWatch without keeping a Maven session active, or if you want to create a desktop shortcut, you can package it into a standalone JAR file.

**Step 1: Build the JAR**
Compile and package the project into the `target/` directory:
```terminal
mvn clean package
```

**Step 2: Run the JAR**
The build produces a **fat JAR** (app + JavaFX + native libraries for your OS). Run it with:
```terminal
java -jar target/capswatch-1.0.0.jar
```

*Note:* Build on the same OS you plan to run on (e.g. build on Linux for Linux). The JAR embeds platform-specific JavaFX natives selected at build time.

---
# Important Note on Wayland & Background Monitoring

Unlike traditional X11 indicators that fail when typing in Wayland-native applications (such as browsers or pgAdmin), CapsWatch monitors the Linux kernel LED state directly. This ensures **real-time global updates** regardless of whether the JavaFX window is focused or what display server (Wayland or X11) you are using.

