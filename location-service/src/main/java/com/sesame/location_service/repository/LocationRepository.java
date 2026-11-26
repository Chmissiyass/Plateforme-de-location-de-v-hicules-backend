package com.sesame.location_service.repository;

import com.sesame.location_service.model.Location;
import com.sesame.location_service.model.StatutLocation;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class LocationRepository {

    private final Map<Long, Location> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public LocationRepository() {
        initSampleData();
    }

    private void initSampleData() {
        save(new Location(null, 1L, 2L, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 26),
                null, 12400, null, new BigDecimal("130.00"), new BigDecimal("702.00"), BigDecimal.ZERO,
                StatutLocation.EN_COURS, LocalDateTime.of(2026, 11, 19, 10, 30)));

        save(new Location(null, 2L, 6L, LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25),
                null, 6200, null, new BigDecimal("210.00"), new BigDecimal("598.50"), BigDecimal.ZERO,
                StatutLocation.EN_COURS, LocalDateTime.of(2026, 11, 21, 14, 15)));

        save(new Location(null, 3L, 1L, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 2),
                null, 18500, null, new BigDecimal("85.00"), new BigDecimal("340.00"), BigDecimal.ZERO,
                StatutLocation.RESERVEE, LocalDateTime.of(2026, 11, 23, 9, 0)));

        save(new Location(null, 1L, 4L, LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 10),
                LocalDate.of(2026, 11, 10), 8100, 8900, new BigDecimal("160.00"), new BigDecimal("720.00"), BigDecimal.ZERO,
                StatutLocation.TERMINEE, LocalDateTime.of(2026, 11, 4, 16, 20)));

        save(new Location(null, 2L, 3L, LocalDate.of(2026, 11, 12), LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 11, 16), 41200, 41850, new BigDecimal("70.00"), new BigDecimal("304.50"), new BigDecimal("105.00"),
                StatutLocation.TERMINEE, LocalDateTime.of(2026, 11, 11, 11, 0)));
    }

    public List<Location> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Location> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Location save(Location location) {
        if (location.getId() == null) {
            location.setId(idGenerator.incrementAndGet());
        }
        if (location.getDateCreation() == null) {
            location.setDateCreation(LocalDateTime.now());
        }
        storage.put(location.getId(), location);
        return location;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Location> findFiltered(StatutLocation statut, Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        return storage.values().stream()
                .filter(l -> statut == null || l.getStatut() == statut)
                .filter(l -> clientId == null || l.getClientId().equals(clientId))
                .filter(l -> vehiculeId == null || l.getVehiculeId().equals(vehiculeId))
                .filter(l -> dateDebut == null || !l.getDateDebut().isBefore(dateDebut))
                .filter(l -> dateFin == null || !l.getDateFinPrevue().isAfter(dateFin))
                .sorted((a, b) -> b.getDateCreation().compareTo(a.getDateCreation()))
                .collect(Collectors.toList());
    }

    public long countCompletedByClient(Long clientId) {
        return storage.values().stream()
                .filter(l -> l.getClientId().equals(clientId) && l.getStatut() == StatutLocation.TERMINEE)
                .count();
    }
}
