package com.snapselect;

/**
 * Entry point used by the packaged installer. The main class of a JavaFX app
 * must not extend Application when JavaFX is on the classpath, so this class
 * simply hands over to MainApplication.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApplication.main(args);
    }
}
