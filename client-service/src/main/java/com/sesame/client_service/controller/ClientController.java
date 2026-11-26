package com.sesame.client_service.controller;

import com.sesame.client_service.dto.CategorieUpdateRequest;
import com.sesame.client_service.dto.EligibiliteResponse;
import com.sesame.client_service.exception.ResourceConflictException;
import com.sesame.client_service.exception.ResourceNotFoundException;
import com.sesame.client_service.model.Client;
import com.sesame.client_service.repository.ClientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientRepository clientRepository;

    public ClientController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @GetMapping
    public ResponseEntity<List<Client>> getClients(@RequestParam(required = false, name = "q") String search) {
        return ResponseEntity.ok(clientRepository.search(search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        Client c = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client avec l'ID " + id + " introuvable."));
        return ResponseEntity.ok(c);
    }

    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody Client client) {
        // Règles de gestion : CIN, email et numéro de permis sont uniques (409 sinon)
        if (clientRepository.findByCin(client.getCin()).isPresent()) {
            throw new ResourceConflictException("Conflit (409) : Le CIN " + client.getCin() + " est déjà enregistré.");
        }
        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new ResourceConflictException("Conflit (409) : L'adresse email " + client.getEmail() + " est déjà utilisée.");
        }
        if (clientRepository.findByNumeroPermis(client.getNumeroPermis()).isPresent()) {
            throw new ResourceConflictException("Conflit (409) : Le numéro de permis " + client.getNumeroPermis() + " est déjà enregistré.");
        }

        client.setId(null);
        Client created = clientRepository.save(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @Valid @RequestBody Client client) {
        clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client avec l'ID " + id + " introuvable."));

        // Vérification des unicité pour les autres clients
        clientRepository.findByCin(client.getCin()).ifPresent(c -> {
            if (!c.getId().equals(id)) {
                throw new ResourceConflictException("Conflit (409) : Le CIN " + client.getCin() + " est déjà enregistré.");
            }
        });
        clientRepository.findByEmail(client.getEmail()).ifPresent(c -> {
            if (!c.getId().equals(id)) {
                throw new ResourceConflictException("Conflit (409) : L'email " + client.getEmail() + " est déjà utilisé.");
            }
        });
        clientRepository.findByNumeroPermis(client.getNumeroPermis()).ifPresent(c -> {
            if (!c.getId().equals(id)) {
                throw new ResourceConflictException("Conflit (409) : Le numéro de permis " + client.getNumeroPermis() + " est déjà utilisé.");
            }
        });

        client.setId(id);
        Client updated = clientRepository.save(client);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client avec l'ID " + id + " introuvable."));

        clientRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eligibilite")
    public ResponseEntity<EligibiliteResponse> checkEligibilite(@PathVariable Long id) {
        Client c = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client avec l'ID " + id + " introuvable."));

        LocalDate today = LocalDate.now();
        int age = Period.between(c.getDateNaissance(), today).getYears();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, c.getDateExpirationPermis());
        boolean permisValide = daysUntilExpiry > 0;

        boolean eligible = (age >= 21) && permisValide;
        StringBuilder motif = new StringBuilder();

        if (age < 21) {
            motif.append("Âge insuffisant (").append(age).append(" ans, minimum 21 ans requis). ");
        }
        if (!permisValide) {
            motif.append("Permis de conduire expiré depuis le ").append(c.getDateExpirationPermis()).append(". ");
        }
        if (eligible) {
            motif.append("Client éligible à la location.");
        }

        EligibiliteResponse response = new EligibiliteResponse(eligible, age, permisValide, daysUntilExpiry, motif.toString().trim());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/categorie")
    public ResponseEntity<Client> updateCategorie(@PathVariable Long id, @Valid @RequestBody CategorieUpdateRequest request) {
        Client c = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client avec l'ID " + id + " introuvable."));

        c.setCategorieClient(request.getCategorie());
        Client updated = clientRepository.save(c);
        return ResponseEntity.ok(updated);
    }
}
