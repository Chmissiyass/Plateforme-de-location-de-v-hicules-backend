package com.sesame.vehicule_service.controller;

import com.sesame.vehicule_service.dto.StatutUpdateRequest;
import com.sesame.vehicule_service.exception.BusinessRuleException;
import com.sesame.vehicule_service.exception.ResourceConflictException;
import com.sesame.vehicule_service.exception.ResourceNotFoundException;
import com.sesame.vehicule_service.model.Carburant;
import com.sesame.vehicule_service.model.StatutVehicule;
import com.sesame.vehicule_service.model.Vehicule;
import com.sesame.vehicule_service.repository.VehiculeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {

    private final VehiculeRepository vehiculeRepository;

    public VehiculeController(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    @GetMapping
    public ResponseEntity<List<Vehicule>> getAllVehicules(
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Carburant carburant,
            @RequestParam(required = false) StatutVehicule statut,
            @RequestParam(required = false) BigDecimal prixMax) {
        return ResponseEntity.ok(vehiculeRepository.findFiltered(categorie, carburant, statut, prixMax));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehicule> getVehiculeById(@PathVariable Long id) {
        Vehicule v = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule avec l'ID " + id + " introuvable."));
        return ResponseEntity.ok(v);
    }

    @PostMapping
    public ResponseEntity<Vehicule> createVehicule(@Valid @RequestBody Vehicule vehicule) {
        // Règle 1 : L'immatriculation est unique (erreur 409 sinon)
        if (vehiculeRepository.findByImmatriculation(vehicule.getImmatriculation()).isPresent()) {
            throw new ResourceConflictException("Conflit (409) : L'immatriculation " + vehicule.getImmatriculation() + " existe déjà.");
        }

        // Règle 2 : L'année doit être cohérente (<= année courante)
        int currentYear = Year.now().getValue();
        if (vehicule.getAnnee() > currentYear) {
            throw new BusinessRuleException("L'année du véhicule ne peut pas dépasser l'année courante (" + currentYear + ").");
        }

        // Règle 3 : Le prix journalier doit être strictement positif
        if (vehicule.getPrixJournalier().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Le prix journalier doit être strictement positif.");
        }

        vehicule.setId(null);
        Vehicule created = vehiculeRepository.save(vehicule);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehicule> updateVehicule(@PathVariable Long id, @Valid @RequestBody Vehicule vehicule) {
        Vehicule existing = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule avec l'ID " + id + " introuvable."));

        // Vérifier conflit immatriculation si modifiée
        vehiculeRepository.findByImmatriculation(vehicule.getImmatriculation())
                .ifPresent(other -> {
                    if (!other.getId().equals(id)) {
                        throw new ResourceConflictException("Conflit (409) : L'immatriculation " + vehicule.getImmatriculation() + " existe déjà.");
                    }
                });

        int currentYear = Year.now().getValue();
        if (vehicule.getAnnee() > currentYear) {
            throw new BusinessRuleException("L'année du véhicule ne peut pas être supérieure à " + currentYear);
        }

        vehicule.setId(id);
        Vehicule updated = vehiculeRepository.save(vehicule);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicule(@PathVariable Long id) {
        Vehicule v = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule avec l'ID " + id + " introuvable."));

        // Règle : Suppression refusée si véhicule loué
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessRuleException("Suppression refusée : Le véhicule " + v.getImmatriculation() + " est actuellement en cours de location.");
        }

        vehiculeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Vehicule> updateStatut(@PathVariable Long id, @Valid @RequestBody StatutUpdateRequest request) {
        Vehicule v = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule avec l'ID " + id + " introuvable."));

        v.setStatut(request.getStatut());
        Vehicule updated = vehiculeRepository.save(v);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Vehicule>> getVehiculesDisponibles(
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin) {
        // Retourne les véhicules avec statut DISPONIBLE (non en maintenance, non loués)
        return ResponseEntity.ok(vehiculeRepository.findDisponibles());
    }
}
