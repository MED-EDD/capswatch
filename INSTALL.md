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

The app uses the `xset` utility to detect the Caps Lock state. This is standard on `X11` systems.

*Check if available:*
```terminal
xset q | grep "Caps Lock"
```
If you get an error, you may need to install the `x11-xserver-utils` package (Ubuntu/Debian).
---
# 3. Execution Steps

Once you have Java and Maven installed, follow these steps to run the application:

# Step 1: Open Terminal
Navigate to the root folder of the project (`capswatch`).

# Step 2: Compile and Run
Run the following command. Maven will automatically download `JavaFX` the first time you run this.

```terminal
mvn javafx:run
```

# Step 3: (Optional) Build a JAR file
If you want to create a package that you can run later:
```terminal
mvn clean package
```
The resulting file will be in the `target/` folder.

# Important Note on Wayland
If you are using a modern Linux distribution with `Wayland` (like Ubuntu 22.04+ or Fedora), ensure that `XWayland` is enabled, as `xset` is an `X11` utility.

