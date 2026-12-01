package com.example.bus_station_management_system.repository.in_sql;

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
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Creates one MySQL-backed repository per entity when the "mysql" profile is active.
 * Spring Data generates each XxxJpaRepository and passes it into the matching bean method.
 * The @Profile matters: in the other profiles JPA is switched off, so these JPA beans don't exist.
 */
@Configuration
@Profile("mysql")
public class SqlRepositoryConfig {

    @Bean
    IRepository<Bus> busRepository(BusJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<BusStation> busStationRepository(BusStationJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<BusTrip> busTripRepository(BusTripJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<Driver> driverRepository(DriverJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<DutyAssignment> dutyAssignmentRepository(DutyAssignmentJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<Passenger> passengerRepository(PassengerJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<Route> routeRepository(RouteJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<Ticket> ticketRepository(TicketJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }

    @Bean
    IRepository<TripManager> tripManagerRepository(TripManagerJpaRepository jpa) {
        return new SqlRepository<>(jpa);
    }
}

interface BusStationJpaRepository extends JpaRepository<BusStation, String> {
}

interface BusJpaRepository extends JpaRepository<Bus, String> {
}

interface BusTripJpaRepository extends JpaRepository<BusTrip, String> {
}

interface DriverJpaRepository extends JpaRepository<Driver, String> {
}

interface DutyAssignmentJpaRepository extends JpaRepository<DutyAssignment, String> {
}

interface PassengerJpaRepository extends JpaRepository<Passenger, String> {
}

interface RouteJpaRepository extends JpaRepository<Route, String> {
}

interface TicketJpaRepository extends JpaRepository<Ticket, String> {
}

interface TripManagerJpaRepository extends JpaRepository<TripManager, String> {
}