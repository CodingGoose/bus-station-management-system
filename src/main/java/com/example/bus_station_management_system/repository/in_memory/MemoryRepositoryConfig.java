package com.example.bus_station_management_system.repository.in_memory;

import com.example.bus_station_management_system.model.Bus;
import com.example.bus_station_management_system.model.BusStation;
import com.example.bus_station_management_system.model.BusTrip;
import com.example.bus_station_management_system.model.Driver;
import com.example.bus_station_management_system.model.DutyAssignment;
import com.example.bus_station_management_system.model.Passenger;
import com.example.bus_station_management_system.model.Route;
import com.example.bus_station_management_system.model.Ticket;
import com.example.bus_station_management_system.model.TripManager;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Creates one in-memory repository per entity when the "memory" profile is active.
 * The return type IRepository<Entity> is what the services inject, so Spring matches
 * each bean to its service by the generic type.
 */
@Configuration
@Profile("memory")
public class MemoryRepositoryConfig {

    @Bean
    public IRepository<Bus> busRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<BusStation> busStationRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<BusTrip> busTripRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<Driver> driverRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<DutyAssignment> dutyAssignmentRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<Passenger> passengerRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<Route> routeRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<Ticket> ticketRepository() {
        return new InMemoryRepository<>();
    }

    @Bean
    public IRepository<TripManager> tripManagerRepository() {
        return new InMemoryRepository<>();
    }
}
