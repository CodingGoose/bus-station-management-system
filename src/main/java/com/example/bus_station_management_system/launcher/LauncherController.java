package com.example.bus_station_management_system.launcher;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.Map;

import static com.example.bus_station_management_system.BusStationManagementSystemApplication.PROFILE_FILE;
import static com.example.bus_station_management_system.BusStationManagementSystemApplication.PROFILE_MEMORY;
import static com.example.bus_station_management_system.BusStationManagementSystemApplication.PROFILE_MYSQL;

@Controller
@Profile(ProfileLauncher.PROFILE)
public class LauncherController {

    /** Profile name → [button label, short description] */
    private static final Map<String, String[]> PROFILES = new LinkedHashMap<>();
    static {
        PROFILES.put(PROFILE_MEMORY, new String[]{"In memory", "Sample data, reset on every start"});
        PROFILES.put(PROFILE_FILE, new String[]{"JSON files", "Data saved in resources/data"});
        PROFILES.put(PROFILE_MYSQL, new String[]{"MySQL", "Needs the docker-compose database running"});
    }

    private final ProfileChoice choice;

    public LauncherController(ProfileChoice choice) {
        this.choice = choice;
    }

    @GetMapping("/")
    public String showPicker(Model model) {
        if (choice.isChosen()) {
            // A profile was picked and the real app is starting; keep showing the wait page
            return "launcher/starting";
        }
        model.addAttribute("profiles", PROFILES);
        model.addAttribute("errorMessage", choice.getErrorMessage());
        return "launcher/choose";
    }

    @PostMapping("/start")
    public String start(@RequestParam String profile, Model model) {
        if (!PROFILES.containsKey(profile) || choice.isChosen()) {
            return "redirect:/";
        }
        model.addAttribute("profileLabel", PROFILES.get(profile)[0]);
        choice.choose(profile);
        return "launcher/starting";
    }
}
