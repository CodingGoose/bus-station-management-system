package com.example.bus_station_management_system;

import com.example.bus_station_management_system.launcher.ProfileLauncher;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.util.Arrays;

@SpringBootApplication
public class BusStationManagementSystemApplication {

	public static final String PROFILE_MEMORY = "memory";
	public static final String PROFILE_FILE = "file";
	public static final String PROFILE_MYSQL = "mysql";

	// Remembers the chosen profile across devtools restarts, so the picker is shown only once
	private static final String PROP_SELECTED_PROFILE = "app.selected.profile";

	public static void main(String[] args) {
		String profile = resolveInitialProfile(args);
		if (profile != null && !profile.isBlank()) {
			// Profile given up front (or already picked before a devtools restart): skip the picker
			startApp(profile, args);
			return;
		}

		// Show the picker page in the browser; if the chosen profile fails to start, show it again with the error
		String errorMessage = null;
		while (true) {
			String chosen = ProfileLauncher.awaitChoice(args, errorMessage);
			try {
				startApp(chosen, args);
				return;
			} catch (RuntimeException e) {
				if (isDevtoolsRestartSignal(e)) {
					throw e;
				}
				System.clearProperty(PROP_SELECTED_PROFILE);
				System.clearProperty("spring.profiles.active");
				// When MySQL is down, Hibernate throws a dialect error and only logs the connection failure
				String hint = PROFILE_MYSQL.equals(chosen)
						? " Is the MySQL database running? Start it with 'docker compose up -d'."
						: "";
				errorMessage = "Could not start with profile '" + chosen + "'." + hint
						+ " Details: " + rootCauseMessage(e);
			}
		}
	}

	private static void startApp(String profile, String[] args) {
		String normalizedProfile = profile.trim();
		System.setProperty(PROP_SELECTED_PROFILE, normalizedProfile);
		System.setProperty("spring.profiles.active", normalizedProfile);

		String[] profiles = Arrays.stream(normalizedProfile.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toArray(String[]::new);

		new SpringApplicationBuilder(BusStationManagementSystemApplication.class)
				.profiles(profiles)
				.run(args);
	}

	private static String resolveInitialProfile(String[] args) {
		String selected = System.getProperty(PROP_SELECTED_PROFILE);
		if (selected != null && !selected.isBlank()) {
			return selected;
		}
		String activeSysProp = System.getProperty("spring.profiles.active");
		if (activeSysProp != null && !activeSysProp.isBlank()) {
			return activeSysProp;
		}
		String activeEnv = System.getenv("SPRING_PROFILES_ACTIVE");
		if (activeEnv != null && !activeEnv.isBlank()) {
			return activeEnv;
		}
		return Arrays.stream(args)
				.filter(arg -> arg.startsWith("--spring.profiles.active="))
				.map(arg -> arg.substring("--spring.profiles.active=".length()))
				.filter(val -> !val.isBlank())
				.findFirst()
				.orElse(null);
	}

	// Devtools stops the first start with this exception and re-runs main in a new thread; it is not a failure
	private static boolean isDevtoolsRestartSignal(Throwable e) {
		return e.getClass().getSimpleName().equals("SilentExitException");
	}

	private static String rootCauseMessage(Throwable e) {
		Throwable cause = e;
		while (cause.getCause() != null && cause.getCause() != cause) {
			cause = cause.getCause();
		}
		String message = cause.getMessage();
		return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
	}
}
