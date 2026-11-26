package com.sesame.client_service.repository;

import com.sesame.client_service.model.CategorieClient;
import com.sesame.client_service.model.Client;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ClientRepository {

    private final Map<Long, Client> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public ClientRepository() {
        initSampleData();
    }

    private void initSampleData() {
        save(new Client(null, "09876543", "Ben Salah", "Amine", LocalDate.of(1995, 4, 12),
                "amine.bensalah@email.tn", "+216 98 123 456", "14 Rue Habib Bourguiba, Tunis",
                "TN-95-10482", LocalDate.of(2028, 6, 30), CategorieClient.VIP, LocalDate.of(2023, 1, 15)));

        save(new Client(null, "11223344", "Mansour", "Sarra", LocalDate.of(1999, 9, 24),
                "sarra.mansour@gmail.com", "+216 22 987 654", "8 Avenue de la Liberté, Ariana",
                "TN-18-99431", LocalDate.of(2027, 11, 15), CategorieClient.FIDELE, LocalDate.of(2023, 8, 10)));

        save(new Client(null, "07654321", "Trabelsi", "Youssef", LocalDate.of(1990, 12, 5),
                "youssef.trabelsi@yahoo.fr", "+216 55 432 109", "22 Rue des Orangers, La Marsa",
                "TN-08-54120", LocalDate.of(2029, 3, 20), CategorieClient.STANDARD, LocalDate.of(2024, 2, 1)));

        save(new Client(null, "14567890", "Gharbi", "Ines", LocalDate.of(2001, 3, 18),
                "ines.gharbi@outlook.com", "+216 24 556 778", "45 Rue de Sousse, Sfax",
                "TN-20-88419", LocalDate.of(2025, 1, 10), CategorieClient.STANDARD, LocalDate.of(2024, 5, 12)));

        save(new Client(null, "15890123", "Dridi", "Mohamed", LocalDate.of(2006, 8, 14),
                "m.dridi@student.tn", "+216 93 112 233", "3 Cité Ennasr, Bizerte",
                "TN-24-11002", LocalDate.of(2030, 1, 1), CategorieClient.STANDARD, LocalDate.of(2024, 10, 1)));
    }

    public List<Client> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Optional<Client> findByCin(String cin) {
        if (cin == null) return Optional.empty();
        return storage.values().stream()
                .filter(c -> c.getCin().trim().equalsIgnoreCase(cin.trim()))
                .findFirst();
    }

    public Optional<Client> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return storage.values().stream()
                .filter(c -> c.getEmail().trim().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public Optional<Client> findByNumeroPermis(String permis) {
        if (permis == null) return Optional.empty();
        return storage.values().stream()
                .filter(c -> c.getNumeroPermis().trim().equalsIgnoreCase(permis.trim()))
                .findFirst();
    }

    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(idGenerator.incrementAndGet());
        }
        if (client.getDateInscription() == null) {
            client.setDateInscription(LocalDate.now());
        }
        storage.put(client.getId(), client);
        return client;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Client> search(String query) {
        if (query == null || query.isBlank()) {
            return storage.values().stream()
                    .sorted(Comparator.comparing(Client::getId))
                    .collect(Collectors.toList());
        }
        String q = query.toLowerCase().trim();
        return storage.values().stream()
                .filter(c -> c.getNom().toLowerCase().contains(q) ||
                        c.getPrenom().toLowerCase().contains(q) ||
                        c.getCin().toLowerCase().contains(q) ||
                        c.getEmail().toLowerCase().contains(q) ||
                        c.getNumeroPermis().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Client::getId))
                .collect(Collectors.toList());
    }
}
