package com.sesame.location_service.service;

import com.sesame.location_service.client.ClientServiceClient;
import com.sesame.location_service.client.VehiculeServiceClient;
import com.sesame.location_service.dto.*;
import com.sesame.location_service.exception.BusinessRuleException;
import com.sesame.location_service.exception.ResourceNotFoundException;
import com.sesame.location_service.model.Location;
import com.sesame.location_service.model.StatutLocation;
import com.sesame.location_service.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LocationBusinessService {

    private final LocationRepository locationRepository;
    private final VehiculeServiceClient vehiculeClient;
    private final ClientServiceClient clientClient;

    public LocationBusinessService(LocationRepository locationRepository,
                                   VehiculeServiceClient vehiculeClient,
                                   ClientServiceClient clientClient) {
        this.locationRepository = locationRepository;
        this.vehiculeClient = vehiculeClient;
        this.clientClient = clientClient;
    }

    public List<EnrichedLocationDTO> getAllEnriched(StatutLocation statut, Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        List<Location> locs = locationRepository.findFiltered(statut, clientId, vehiculeId, dateDebut, dateFin);
        return locs.stream().map(this::enrich).collect(Collectors.toList());
    }

    public EnrichedLocationDTO getEnrichedById(Long id) {
        Location l = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location avec l'ID " + id + " introuvable."));
        return enrich(l);
    }

    public SimulationResult simulatePrice(SimulationRequest req) {
        if (!req.getDateFinPrevue().isAfter(req.getDateDebut())) {
            throw new BusinessRuleException("La date de fin prévue doit être postérieure à la date de début.");
        }

        long nbJours = Math.max(1, ChronoUnit.DAYS.between(req.getDateDebut(), req.getDateFinPrevue()));

        // Appel inter-service véhicule
        VehiculeDTO vehicule = vehiculeClient.getVehiculeById(req.getVehiculeId())
                .orElseGet(() -> {
                    VehiculeDTO fallback = new VehiculeDTO();
                    fallback.setPrixJournalier(new BigDecimal("100.00"));
                    return fallback;
                });

        // Appel inter-service client
        ClientDTO client = clientClient.getClientById(req.getClientId())
                .orElseGet(() -> {
                    ClientDTO fallback = new ClientDTO();
                    fallback.setCategorieClient("STANDARD");
                    return fallback;
                });

        BigDecimal prixJournalier = vehicule.getPrixJournalier();
        BigDecimal prixBase = prixJournalier.multiply(BigDecimal.valueOf(nbJours));

        double remisePct = 0.0;
        String cat = client.getCategorieClient() != null ? client.getCategorieClient() : "STANDARD";
        if ("FIDELE".equalsIgnoreCase(cat)) {
            remisePct = 5.0;
        } else if ("VIP".equalsIgnoreCase(cat)) {
            remisePct = 10.0;
        }

        BigDecimal montantRemise = prixBase.multiply(BigDecimal.valueOf(remisePct / 100.0)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montantTotal = prixBase.subtract(montantRemise).setScale(2, RoundingMode.HALF_UP);

        return new SimulationResult(nbJours, prixJournalier, prixBase, cat, remisePct, montantRemise, montantTotal);
    }

    public Location createReservation(LocationCreateRequest req) {
        if (!req.getDateFinPrevue().isAfter(req.getDateDebut())) {
            throw new BusinessRuleException("La date de fin prévue doit être postérieure à la date de début.");
        }

        // 1. Contrôle inter-service éligibilité client
        Optional<EligibiliteDTO> eligOpt = clientClient.checkEligibilite(req.getClientId());
        if (eligOpt.isPresent() && !eligOpt.get().isEligible()) {
            throw new BusinessRuleException("Client inéligible (400) : " + eligOpt.get().getMotif());
        }

        // 2. Contrôle disponibilité véhicule
        VehiculeDTO vehicule = vehiculeClient.getVehiculeById(req.getVehiculeId())
                .orElseThrow(() -> new BusinessRuleException("Véhicule introuvable"));

        if ("MAINTENANCE".equalsIgnoreCase(vehicule.getStatut())) {
            throw new BusinessRuleException("Le véhicule est actuellement en maintenance.");
        }

        SimulationRequest simReq = new SimulationRequest();
        simReq.setClientId(req.getClientId());
        simReq.setVehiculeId(req.getVehiculeId());
        simReq.setDateDebut(req.getDateDebut());
        simReq.setDateFinPrevue(req.getDateFinPrevue());
        SimulationResult sim = simulatePrice(simReq);

        Location loc = new Location();
        loc.setClientId(req.getClientId());
        loc.setVehiculeId(req.getVehiculeId());
        loc.setDateDebut(req.getDateDebut());
        loc.setDateFinPrevue(req.getDateFinPrevue());
        loc.setKmDepart(vehicule.getKilometrage() != null ? vehicule.getKilometrage() : 0);
        loc.setPrixJournalierApplique(vehicule.getPrixJournalier());
        loc.setMontantTotal(sim.getMontantTotal());
        loc.setPenalite(BigDecimal.ZERO);
        loc.setStatut(StatutLocation.RESERVEE);
        loc.setDateCreation(LocalDateTime.now());

        return locationRepository.save(loc);
    }

    public Location startRental(Long id) {
        Location loc = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable"));

        if (loc.getStatut() != StatutLocation.RESERVEE) {
            throw new BusinessRuleException("Seule une réservation au statut RESERVEE peut être démarrée.");
        }

        // Appel inter-service : passage du véhicule à LOUE
        vehiculeClient.updateStatut(loc.getVehiculeId(), "LOUE");

        loc.setStatut(StatutLocation.EN_COURS);
        return locationRepository.save(loc);
    }

    public ReturnResult returnRental(Long id, ReturnRequest req) {
        Location loc = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable"));

        if (loc.getStatut() != StatutLocation.EN_COURS && loc.getStatut() != StatutLocation.RESERVEE) {
            throw new BusinessRuleException("Impossible d'enregistrer le retour pour une location au statut " + loc.getStatut());
        }

        if (req.getKmRetour() < loc.getKmDepart()) {
            throw new BusinessRuleException("Le kilométrage de retour (" + req.getKmRetour() +
                    " km) ne peut pas être inférieur au départ (" + loc.getKmDepart() + " km).");
        }

        LocalDate returnDate = req.getDateRetourEffectif() != null ? req.getDateRetourEffectif() : LocalDate.now();
        loc.setDateRetourEffectif(returnDate);
        loc.setKmRetour(req.getKmRetour());

        // Calcul pénalité de retard : 1.5 * prixJournalier par jour de retard
        long joursRetard = 0;
        BigDecimal penalite = BigDecimal.ZERO;
        if (returnDate.isAfter(loc.getDateFinPrevue())) {
            joursRetard = ChronoUnit.DAYS.between(loc.getDateFinPrevue(), returnDate);
            penalite = loc.getPrixJournalierApplique()
                    .multiply(new BigDecimal("1.5"))
                    .multiply(BigDecimal.valueOf(joursRetard))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        loc.setPenalite(penalite);
        loc.setMontantTotal(loc.getMontantTotal().add(penalite));
        loc.setStatut(StatutLocation.TERMINEE);
        Location saved = locationRepository.save(loc);

        // Appel inter-service : remise du véhicule en DISPONIBLE
        vehiculeClient.updateStatut(loc.getVehiculeId(), "DISPONIBLE");

        // Appel inter-service : mise à jour automatique de la fidélité client
        long terminees = locationRepository.countCompletedByClient(loc.getClientId());
        if (terminees >= 15) {
            clientClient.updateCategorie(loc.getClientId(), "VIP");
        } else if (terminees >= 5) {
            clientClient.updateCategorie(loc.getClientId(), "FIDELE");
        }

        int kmParcourus = req.getKmRetour() - loc.getKmDepart();
        return new ReturnResult(saved, kmParcourus, joursRetard, penalite, saved.getMontantTotal());
    }

    public Location cancelRental(Long id) {
        Location loc = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable"));

        if (loc.getStatut() == StatutLocation.TERMINEE) {
            throw new BusinessRuleException("Une location terminée ne peut pas être annulée.");
        }

        if (loc.getStatut() == StatutLocation.EN_COURS) {
            vehiculeClient.updateStatut(loc.getVehiculeId(), "DISPONIBLE");
        }

        loc.setStatut(StatutLocation.ANNULEE);
        return locationRepository.save(loc);
    }

    public StatistiquesResponse getStatistiques() {
        List<Location> all = locationRepository.findAll();

        BigDecimal caTotal = all.stream()
                .filter(l -> l.getStatut() != StatutLocation.ANNULEE)
                .map(Location::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate now = LocalDate.now();
        BigDecimal caMois = all.stream()
                .filter(l -> l.getStatut() != StatutLocation.ANNULEE &&
                        l.getDateDebut().getYear() == now.getYear() &&
                        l.getDateDebut().getMonth() == now.getMonth())
                .map(Location::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int total = all.size();
        int enCours = (int) all.stream().filter(l -> l.getStatut() == StatutLocation.EN_COURS).count();
        int reservees = (int) all.stream().filter(l -> l.getStatut() == StatutLocation.RESERVEE).count();
        int terminees = (int) all.stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE).count();
        int annulees = (int) all.stream().filter(l -> l.getStatut() == StatutLocation.ANNULEE).count();

        double tauxOcc = total > 0 ? (enCours * 100.0) / total : 0.0;

        StatistiquesResponse res = new StatistiquesResponse();
        res.setChiffreAffairesTotal(caTotal.setScale(2, RoundingMode.HALF_UP));
        res.setChiffreAffairesMois(caMois.setScale(2, RoundingMode.HALF_UP));
        res.setTotalLocations(total);
        res.setLocationsEnCours(enCours);
        res.setLocationsReservees(reservees);
        res.setLocationsTerminees(terminees);
        res.setLocationsAnnulees(annulees);
        res.setTauxOccupation(Math.round(tauxOcc * 10.0) / 10.0);
        res.setTopVehicules(List.of());

        return res;
    }

    private EnrichedLocationDTO enrich(Location l) {
        ClientDTO client = clientClient.getClientById(l.getClientId()).orElse(null);
        VehiculeDTO vehicule = vehiculeClient.getVehiculeById(l.getVehiculeId()).orElse(null);
        return new EnrichedLocationDTO(l, client, vehicule);
    }
}
