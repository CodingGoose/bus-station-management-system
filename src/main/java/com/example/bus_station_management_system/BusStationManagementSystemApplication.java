package com.example.bus_station_management_system;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

@SpringBootApplication
public class BusStationManagementSystemApplication {

	public static final String PROFILE_MEMORY = "memory";
	public static final String PROFILE_FILE = "file";
	public static final String PROFILE_MYSQL = "mysql";

	private static final String PROP_SELECTED_PROFILE = "app.selected.profile";

	public static void main(String[] args) throws IOException {
		String profile = resolveInitialProfile(args);
		boolean isRestart = Thread.currentThread().getName().contains("restartedMain");

		if (profile == null || profile.isBlank()) {
			profile = promptProfile();
			if (!isRestart) {
				System.out.println("Starting with profile: " + profile);
			}
		}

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

	private static String promptProfile() throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

		while (true) {
			System.out.print("Choose profile (1 = memory, 2 = file, 3 = mysql): ");
			System.out.flush();

			String line = reader.readLine();
			if (line == null) {
				throw new IllegalStateException("No input available on standard input to select a Spring profile.");
			}

			switch (line.trim()) {
				case "1" -> {
					return PROFILE_MEMORY;
				}
				case "2" -> {
					return PROFILE_FILE;
				}
				case "3" -> {
					return PROFILE_MYSQL;
				}
				default -> System.out.println("Invalid input. Enter 1, 2, or 3.");
			}
		}
	}

}
