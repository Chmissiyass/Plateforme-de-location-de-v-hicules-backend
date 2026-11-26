package com.sesame.location_service.controller;

import com.sesame.location_service.dto.*;
import com.sesame.location_service.model.Location;
import com.sesame.location_service.model.StatutLocation;
import com.sesame.location_service.service.LocationBusinessService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationBusinessService locationService;

    public LocationController(LocationBusinessService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<List<EnrichedLocationDTO>> getLocations(
            @RequestParam(required = false) StatutLocation statut,
            @RequestParam(required = false) Long client,
            @RequestParam(required = false) Long vehicule,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(locationService.getAllEnriched(statut, client, vehicule, dateDebut, dateFin));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrichedLocationDTO> getLocationById(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.getEnrichedById(id));
    }

    @PostMapping
    public ResponseEntity<Location> createLocation(@Valid @RequestBody LocationCreateRequest request) {
        Location created = locationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/simulation")
    public ResponseEntity<SimulationResult> simulatePrice(@Valid @RequestBody SimulationRequest request) {
        return ResponseEntity.ok(locationService.simulatePrice(request));
    }

    @PatchMapping("/{id}/depart")
    public ResponseEntity<Location> startRental(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.startRental(id));
    }

    @PatchMapping("/{id}/retour")
    public ResponseEntity<ReturnResult> returnRental(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.ok(locationService.returnRental(id, request));
    }

    @PatchMapping("/{id}/annulation")
    public ResponseEntity<Location> cancelRental(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.cancelRental(id));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesResponse> getStatistiques() {
        return ResponseEntity.ok(locationService.getStatistiques());
    }
}
