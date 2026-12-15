package com.rallyapp.rallymaster.keycloak;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/** Provisions and looks up RallyMaster realm users through Keycloak's Admin API. */
@Service
public class KeycloakUserProvisioningService {
  private final RestTemplate http;
  private final ObjectMapper objectMapper;
  private final String issuer;
  private final String adminClientId;
  private final String adminClientSecret;
  private final String webClientId;
  private final String webBaseUrl;

  public KeycloakUserProvisioningService(
      RestTemplate http, ObjectMapper objectMapper,
      @Value("${rallymaster.keycloak.issuer:https://login.tigercraftsoftware.com/realms/rallymaster}") String issuer,
      @Value("${rallymaster.keycloak.admin-client-id:rallymaster-admin-api}") String adminClientId,
      @Value("${rallymaster.keycloak.admin-client-secret:}") String adminClientSecret,
      @Value("${rallymaster.keycloak.web-client-id:rallymaster-web}") String webClientId,
      @Value("${rallymaster.web-base-url:https://rallymaster.tigercraftsoftware.com}") String webBaseUrl) {
    this.http = http; this.objectMapper = objectMapper; this.issuer = issuer;
    this.adminClientId = adminClientId; this.adminClientSecret = adminClientSecret;
    this.webClientId = webClientId; this.webBaseUrl = webBaseUrl;
  }

  public KeycloakUser findByEmail(String email) {
    List<Map<String, Object>> values = exchange(
        UriComponentsBuilder.fromUriString(adminBase() + "/users")
            .queryParam("email", email).queryParam("exact", true).toUriString(),
        org.springframework.http.HttpMethod.GET, null, new TypeReference<>() {});
    if (values == null || values.isEmpty()) return null;
    Map<String, Object> value = values.getFirst();
    return new KeycloakUser(string(value.get("id")), string(value.get("email")),
        string(value.get("firstName")), string(value.get("lastName")));
  }

  public KeycloakUser createAndInvite(String email, String firstName, String lastName) {
    Map<String, Object> request = Map.of("username", email, "email", email,
        "firstName", value(firstName), "lastName", value(lastName),
        "enabled", true, "emailVerified", false);
    exchange(adminBase() + "/users", org.springframework.http.HttpMethod.POST, request, new TypeReference<Void>() {});
    KeycloakUser user = findByEmail(email);
    if (user == null) throw new IllegalStateException("Keycloak did not return the newly created user.");
    exchange(UriComponentsBuilder.fromUriString(adminBase() + "/users/{id}/execute-actions-email")
        .queryParam("client_id", webClientId).queryParam("redirect_uri", webBaseUrl + "/")
        .buildAndExpand(user.id()).toUriString(), org.springframework.http.HttpMethod.PUT,
        List.of("VERIFY_EMAIL", "UPDATE_PASSWORD"), new TypeReference<Void>() {});
    return user;
  }

  public void updateProfile(String id, String email, String firstName, String lastName) {
    exchange(adminBase() + "/users/" + id, org.springframework.http.HttpMethod.PUT,
        Map.of("username", email, "email", email, "firstName", firstName, "lastName", lastName,
            "enabled", true), new TypeReference<Void>() {});
  }

  private String adminBase() {
    int realm = issuer.indexOf("/realms/");
    if (realm < 0) throw new IllegalStateException("Keycloak issuer must contain /realms/.");
    return issuer.substring(0, realm) + "/admin" + issuer.substring(realm);
  }

  private String accessToken() {
    if (adminClientSecret.isBlank()) throw new IllegalStateException("KEYCLOAK_ADMIN_CLIENT_SECRET is not configured.");
    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    form.add("grant_type", "client_credentials"); form.add("client_id", adminClientId); form.add("client_secret", adminClientSecret);
    Map<String, Object> result = exchange(issuer + "/protocol/openid-connect/token",
        org.springframework.http.HttpMethod.POST, form, new TypeReference<>() {}, false);
    String token = result == null ? null : string(result.get("access_token"));
    if (token == null || token.isBlank()) throw new IllegalStateException("Keycloak did not return an admin access token.");
    return token;
  }

  private <T> T exchange(String url, org.springframework.http.HttpMethod method, Object body,
      TypeReference<T> type) { return exchange(url, method, body, type, true); }

  private <T> T exchange(String url, org.springframework.http.HttpMethod method, Object body,
      TypeReference<T> type, boolean authorize) {
    HttpHeaders headers = new HttpHeaders(); headers.setAccept(List.of(MediaType.APPLICATION_JSON));
    if (authorize) headers.setBearerAuth(accessToken());
    if (body instanceof MultiValueMap) headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    else if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
    String json = http.exchange(url, method, new HttpEntity<>(body, headers), String.class).getBody();
    if (json == null || json.isBlank() || type.getType().equals(Void.class)) return null;
    try { return objectMapper.readValue(json, type); }
    catch (Exception ex) { throw new IllegalStateException("Unable to read Keycloak response.", ex); }
  }

  private static String string(Object value) { return value == null ? null : value.toString(); }
  private static String value(String value) { return value == null ? "" : value; }

  public record KeycloakUser(String id, String email, String firstName, String lastName) { }
}
