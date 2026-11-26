package com.sesame.location_service.client;

import com.sesame.location_service.dto.VehiculeDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class VehiculeServiceClient {

    private final RestClient restClient;
    private final String vehiculeServiceUrl;

    public VehiculeServiceClient(RestClient restClient,
                                 @Value("${driveeasy.services.vehicule-url:http://localhost:8081}") String vehiculeServiceUrl) {
        this.restClient = restClient;
        this.vehiculeServiceUrl = vehiculeServiceUrl;
    }

    public Optional<VehiculeDTO> getVehiculeById(Long id) {
        try {
            VehiculeDTO v = restClient.get()
                    .uri(vehiculeServiceUrl + "/vehicules/" + id)
                    .retrieve()
                    .body(VehiculeDTO.class);
            return Optional.ofNullable(v);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public boolean updateStatut(Long id, String statut) {
        try {
            restClient.patch()
                    .uri(vehiculeServiceUrl + "/vehicules/" + id + "/statut")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("statut", statut))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<VehiculeDTO> getVehiculesDisponibles(String dateDebut, String dateFin) {
        try {
            return restClient.get()
                    .uri(vehiculeServiceUrl + "/vehicules/disponibles?dateDebut=" + dateDebut + "&dateFin=" + dateFin)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<VehiculeDTO>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
