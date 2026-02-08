package com.lanches.LanchoneteIO.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakService {

    @Value("${keycloak.url}")
    private String keycloakUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin-user}")
    private String adminUser;

    @Value("${keycloak.admin-password}")
    private String adminPassword;

    @Value("${keycloak.client-id}")
    private String client;

    @Value("${keycloak.client-secret}")
    private String secret;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String TOKEN_ENDPOINT = "/realms/master/protocol/openid-connect/token";
    private static final String USERS_ENDPOINT = "/admin/realms/%s/users";

    private String getAdminAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "admin-cli");
        body.add("username", adminUser);
        body.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        Map<String, Object> response = restTemplate.postForObject(keycloakUrl + TOKEN_ENDPOINT, request, Map.class);

        return (String) response.get("access_token");
    }

    public String createClientUser(String email, String password) {
        String token = getAdminAccessToken();

        Map<String, Object> user = new HashMap<>();
        user.put("username", email);
        user.put("email", email);
        user.put("enabled", true);
        user.put("credentials", List.of(Map.of(
                "type", "password",
                "value", password,
                "temporary", false
        )));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(user, headers);

        restTemplate.postForEntity(String.format(keycloakUrl + USERS_ENDPOINT, realm), request, String.class);

        ResponseEntity<List<Map<String,Object>>> response = restTemplate.exchange(
                String.format(keycloakUrl + USERS_ENDPOINT + "?username=%s", realm, email),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<Map<String,Object>>>() {}
        );

        List<Map<String,Object>> users = response.getBody();
        if (users == null || users.isEmpty()) {
            throw new RuntimeException("Usuário criado não encontrado no Keycloak!");
        }

        Object idObj = users.get(0).get("id");
        if (idObj == null) {
            throw new RuntimeException("ID do usuário não encontrado no Keycloak!");
        }

        return idObj.toString();
    }

    public String getToken(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", client);
        body.add("client_secret", secret);
        body.add("username", username);
        body.add("password", password);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        Map<String, Object> response = restTemplate.postForObject(
                keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                request,
                Map.class
        );

        return (String) response.get("access_token");
    }
}
