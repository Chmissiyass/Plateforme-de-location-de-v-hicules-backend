package com.sesame.location_service.client;

import com.sesame.location_service.dto.ClientDTO;
import com.sesame.location_service.dto.EligibiliteDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

@Component
public class ClientServiceClient {

    private final RestClient restClient;
    private final String clientServiceUrl;

    public ClientServiceClient(RestClient restClient,
                               @Value("${driveeasy.services.client-url:http://localhost:8082}") String clientServiceUrl) {
        this.restClient = restClient;
        this.clientServiceUrl = clientServiceUrl;
    }

    public Optional<ClientDTO> getClientById(Long id) {
        try {
            ClientDTO c = restClient.get()
                    .uri(clientServiceUrl + "/clients/" + id)
                    .retrieve()
                    .body(ClientDTO.class);
            return Optional.ofNullable(c);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Optional<EligibiliteDTO> checkEligibilite(Long id) {
        try {
            EligibiliteDTO e = restClient.get()
                    .uri(clientServiceUrl + "/clients/" + id + "/eligibilite")
                    .retrieve()
                    .body(EligibiliteDTO.class);
            return Optional.ofNullable(e);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public boolean updateCategorie(Long id, String categorie) {
        try {
            restClient.patch()
                    .uri(clientServiceUrl + "/clients/" + id + "/categorie")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("categorie", categorie))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
