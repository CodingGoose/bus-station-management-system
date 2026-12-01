package com.example.bus_station_management_system.repository.in_sql;

import com.example.bus_station_management_system.model.Route;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class SqlRouteRepository extends SqlRepository<Route> {
    public SqlRouteRepository(RouteJpaRepository jpaRepository) {
        super(jpaRepository);
    }
}

interface RouteJpaRepository extends JpaRepository<Route, String> {
}
