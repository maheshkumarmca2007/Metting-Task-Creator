package com.meetingmom;

/**
 * Launcher class to workaround JavaFX module issues in shaded JAR.
 * This class doesn't extend Application, avoiding module-path requirements.
 */
public class Launcher {
    public static void main(String[] args) {
        MeetingMomApp.main(args);
    }
}
