package com.example.bus_station_management_system.launcher;

import java.util.concurrent.CompletableFuture;

/**
 * Hand-over between the launcher page and {@code main}: the page records the profile the user clicked,
 * {@code main} waits for it. Also carries the error from a previous failed start, if any.
 */
public class ProfileChoice {

    private final String errorMessage;
    private final CompletableFuture<String> chosenProfile = new CompletableFuture<>();

    public ProfileChoice(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() { return errorMessage; }

    public boolean isChosen() { return chosenProfile.isDone(); }

    public void choose(String profile) { chosenProfile.complete(profile); }

    /** Blocks until the user has picked a profile. */
    public String await() { return chosenProfile.join(); }
}
