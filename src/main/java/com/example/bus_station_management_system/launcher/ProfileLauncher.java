package com.example.bus_station_management_system.launcher;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Profile;

/**
 * A small web app that runs before the real one and only shows the profile picker page.
 * It scans just this package, so no repositories, services or database are started.
 * {@code @Profile} keeps the real app (which scans everything) from loading these classes.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackageClasses = ProfileLauncher.class)
@Profile(ProfileLauncher.PROFILE)
public class ProfileLauncher {

    public static final String PROFILE = "launcher";

    private ProfileLauncher() {}

    /**
     * Serves the picker page until the user picks a profile, then shuts the page down
     * (freeing the port for the real app) and returns the chosen profile.
     *
     * @param errorMessage why the previous start failed, shown on the page; null on the first try
     */
    public static String awaitChoice(String[] args, String errorMessage) {
        ProfileChoice choice = new ProfileChoice(errorMessage);
        ConfigurableApplicationContext launcher = new SpringApplicationBuilder(ProfileLauncher.class)
                .profiles(PROFILE)
                .initializers(context -> context.getBeanFactory().registerSingleton("profileChoice", choice))
                .run(args);

        String port = launcher.getEnvironment().getProperty("local.server.port", "8080");
        System.out.println("Open http://localhost:" + port + " to choose a storage profile.");

        String profile = choice.await();
        launcher.close(); // graceful shutdown: the "starting" page is still delivered
        return profile;
    }
}
