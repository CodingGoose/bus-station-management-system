package com.example.bus_station_management_system.service;

import com.example.bus_station_management_system.exception.ValidationException;
import com.example.bus_station_management_system.filter.PassengerFilter;
import com.example.bus_station_management_system.model.Passenger;
import com.example.bus_station_management_system.repository.IRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Service
public class PassengerService extends BaseService<Passenger, PassengerFilter> {

    private final TicketService ticketService;

    public PassengerService(IRepository<Passenger> repository, @Lazy TicketService ticketService) {
        super(repository);
        this.ticketService = ticketService;
    }

    @Override
    protected void validateForCreate(Passenger passenger) {
        requireNonBlank(passenger.getName(), "name", "Passenger name must not be blank.");
        requireNonBlank(passenger.getCurrency(), "currency", "Currency must not be blank.");
    }

    @Override
    protected void validateForDelete(String id) {
        if (ticketService.hasActiveTickets(id)) {
            throw new ValidationException("Cannot delete passenger because they have active tickets.");
        }
    }

    // Only tickets for completed trips are left here; remove them so no ticket points to a missing passenger
    @Override
    protected void beforeDelete(String id) {
        ticketService.findByPassengerId(id).forEach(ticket -> ticketService.delete(ticket.getId()));
    }

    @Override
    protected String label(Passenger passenger) {
        return passenger.getName();
    }

    /** Currencies used by at least one passenger, sorted, for the currency dropdown. */
    public List<String> currencies() {
        return findAll().stream()
                .map(Passenger::getCurrency)
                .filter(currency -> !isBlank(currency))
                .map(String::trim)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    protected Predicate<Passenger> matcher(PassengerFilter filter) {
        Map<String, Long> ticketCounts = ticketService.countByPassengerId(); // counted once for all passengers
        return passenger -> containsText(passenger.getName(), filter.getName())
                && (isBlank(filter.getCurrency()) || filter.getCurrency().equalsIgnoreCase(passenger.getCurrency()))
                && inRange(ticketCounts.getOrDefault(passenger.getId(), 0L),
                        filter.getMinTickets(), filter.getMaxTickets());
    }

    @Override
    protected Map<String, SortField<Passenger>> sortFields() {
        Map<String, Long> ticketCounts = ticketService.countByPassengerId();
        Map<String, SortField<Passenger>> fields = new LinkedHashMap<>();
        fields.put("name", new SortField<>("Name", byText(Passenger::getName)));
        fields.put("currency", new SortField<>("Currency", byText(Passenger::getCurrency)));
        fields.put("tickets", new SortField<>("Number of tickets",
                Comparator.comparingLong(passenger -> ticketCounts.getOrDefault(passenger.getId(), 0L))));
        return fields;
    }
}
