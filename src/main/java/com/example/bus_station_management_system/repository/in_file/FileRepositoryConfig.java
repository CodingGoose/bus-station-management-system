package com.example.bus_station_management_system.repository.in_file;

import com.example.bus_station_management_system.model.Bus;
import com.example.bus_station_management_system.model.BusStation;
import com.example.bus_station_management_system.model.BusTrip;
import com.example.bus_station_management_system.model.Driver;
import com.example.bus_station_management_system.model.DutyAssignment;
import com.example.bus_station_management_system.model.Identifiable;
import com.example.bus_station_management_system.model.Passenger;
import com.example.bus_station_management_system.model.Route;
import com.example.bus_station_management_system.model.Ticket;
import com.example.bus_station_management_system.model.TripManager;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tools.jackson.databind.json.JsonMapper;

/**
 * Creates one JSON-file-backed repository per entity when the "file" profile is active.
 * Each repository reads and writes its own file in app.data-dir.
 */
@Configuration
@Profile("file")
public class FileRepositoryConfig {

    private final JsonMapper mapper;
    private final String dataDir;

    public FileRepositoryConfig(JsonMapper mapper, @Value("${app.data-dir}") String dataDir) {
        this.mapper = mapper;
        this.dataDir = dataDir;
    }

    @Bean
    public IRepository<Bus> busRepository() {
        return fileRepository("bus.json", Bus.class);
    }

    @Bean
    public IRepository<BusStation> busStationRepository() {
        return fileRepository("bus-station.json", BusStation.class);
    }

    @Bean
    public IRepository<BusTrip> busTripRepository() {
        return fileRepository("bus-trip.json", BusTrip.class);
    }

    @Bean
    public IRepository<Driver> driverRepository() {
        return fileRepository("driver.json", Driver.class);
    }

    @Bean
    public IRepository<DutyAssignment> dutyAssignmentRepository() {
        return fileRepository("duty-assignment.json", DutyAssignment.class);
    }

    @Bean
    public IRepository<Passenger> passengerRepository() {
        return fileRepository("passenger.json", Passenger.class);
    }

    @Bean
    public IRepository<Route> routeRepository() {
        return fileRepository("route.json", Route.class);
    }

    @Bean
    public IRepository<Ticket> ticketRepository() {
        return fileRepository("ticket.json", Ticket.class);
    }

    @Bean
    public IRepository<TripManager> tripManagerRepository() {
        return fileRepository("trip-manager.json", TripManager.class);
    }

    private <T extends Identifiable> IRepository<T> fileRepository(String fileName, Class<T> type) {
        return new InFileRepository<>(mapper, dataDir, fileName, type);
    }
}
