package com.example.bus_station_management_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "route")
public class Route implements Identifiable {
    @Id
    @Column(length = 36)
    private String id;
    @NotBlank(message = "Selected origin station does not exist.")
    @Column(name = "origin_id", length = 36, nullable = false)
    private String originId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_id", insertable = false, updatable = false)
    @JsonIgnore
    private BusStation origin;
    @NotBlank(message = "Selected destination station does not exist.")
    @Column(name = "destination_id", length = 36, nullable = false)
    private String destinationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id", insertable = false, updatable = false)
    @JsonIgnore
    private BusStation destination;
    @Positive(message = "Distance must be greater than 0.")
    @Column(nullable = false)
    private double distance;
    @OneToMany(mappedBy = "route")
    @JsonIgnore
    private List<BusTrip> trips = new ArrayList<>();

    public Route() {}

    public Route(String id, String originId, String destinationId, double distance) {
        this.id = id;
        this.originId = originId;
        this.destinationId = destinationId;
        this.distance = distance;
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOriginId() { return originId; }
    public void setOriginId(String originId) { this.originId = originId; }

    public String getDestinationId() { return destinationId; }
    public void setDestinationId(String destinationId) { this.destinationId = destinationId; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public List<BusTrip> getTrips() { return trips; }
    public void setTrips(List<BusTrip> trips) { this.trips = trips; }
}
