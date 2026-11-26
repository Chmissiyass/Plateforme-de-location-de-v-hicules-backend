package com.sesame.vehicule_service.repository;

import com.sesame.vehicule_service.model.Boite;
import com.sesame.vehicule_service.model.Carburant;
import com.sesame.vehicule_service.model.StatutVehicule;
import com.sesame.vehicule_service.model.Vehicule;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class VehiculeRepository {

    private final Map<Long, Vehicule> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public VehiculeRepository() {
        initSampleData();
    }

    private void initSampleData() {
        save(new Vehicule(null, "215-TUN-1042", "Peugeot", "208 GT", 2023, "Bleu Vertigo",
                Carburant.ESSENCE, Boite.MANUELLE, 5, 18500, new BigDecimal("85.00"),
                StatutVehicule.DISPONIBLE, "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "220-TUN-4501", "Volkswagen", "Golf 8 R-Line", 2024, "Gris Dauphin",
                Carburant.DIESEL, Boite.AUTOMATIQUE, 5, 12400, new BigDecimal("130.00"),
                StatutVehicule.LOUE, "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "210-TUN-8832", "Renault", "Clio V", 2022, "Rouge Flamme",
                Carburant.ESSENCE, Boite.MANUELLE, 5, 42000, new BigDecimal("70.00"),
                StatutVehicule.DISPONIBLE, "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "225-TUN-9011", "Toyota", "RAV4 Hybrid", 2024, "Blanc Nacré",
                Carburant.HYBRIDE, Boite.AUTOMATIQUE, 5, 8900, new BigDecimal("160.00"),
                StatutVehicule.DISPONIBLE, "https://images.unsplash.com/photo-1581540222194-0def2dda95b8?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "218-TUN-3321", "Hyundai", "Tucson N-Line", 2023, "Noir Intense",
                Carburant.DIESEL, Boite.AUTOMATIQUE, 5, 27500, new BigDecimal("145.00"),
                StatutVehicule.MAINTENANCE, "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "230-TUN-1289", "Tesla", "Model 3 Long Range", 2024, "Bleu Outremer",
                Carburant.ELECTRIQUE, Boite.AUTOMATIQUE, 5, 6200, new BigDecimal("210.00"),
                StatutVehicule.LOUE, "https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "212-TUN-5567", "Mercedes-Benz", "Classe A 200", 2023, "Argent Polaire",
                Carburant.ESSENCE, Boite.AUTOMATIQUE, 5, 19800, new BigDecimal("175.00"),
                StatutVehicule.DISPONIBLE, "https://images.unsplash.com/photo-1617814076367-b759c7d7e738?auto=format&fit=crop&w=800&q=80"));

        save(new Vehicule(null, "219-TUN-7744", "Dacia", "Duster Prestige", 2022, "Orange Arizona",
                Carburant.DIESEL, Boite.MANUELLE, 5, 51200, new BigDecimal("80.00"),
                StatutVehicule.DISPONIBLE, "https://images.unsplash.com/photo-1502877338535-766e1452684a?auto=format&fit=crop&w=800&q=80"));
    }

    public List<Vehicule> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Vehicule> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<Vehicule> findByImmatriculation(String immatriculation) {
        if (immatriculation == null) return Optional.empty();
        return storage.values().stream()
                .filter(v -> v.getImmatriculation().trim().equalsIgnoreCase(immatriculation.trim()))
                .findFirst();
    }

    public Vehicule save(Vehicule vehicule) {
        if (vehicule.getId() == null) {
            vehicule.setId(idGenerator.incrementAndGet());
        }
        storage.put(vehicule.getId(), vehicule);
        return vehicule;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Vehicule> findFiltered(String categorie, Carburant carburant, StatutVehicule statut, BigDecimal prixMax) {
        return storage.values().stream()
                .filter(v -> categorie == null || categorie.isBlank() ||
                        v.getMarque().toLowerCase().contains(categorie.toLowerCase()) ||
                        v.getModele().toLowerCase().contains(categorie.toLowerCase()))
                .filter(v -> carburant == null || v.getCarburant() == carburant)
                .filter(v -> statut == null || v.getStatut() == statut)
                .filter(v -> prixMax == null || v.getPrixJournalier().compareTo(prixMax) <= 0)
                .sorted(Comparator.comparing(Vehicule::getId))
                .collect(Collectors.toList());
    }

    public List<Vehicule> findDisponibles() {
        return storage.values().stream()
                .filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE)
                .sorted(Comparator.comparing(Vehicule::getId))
                .collect(Collectors.toList());
    }
}
