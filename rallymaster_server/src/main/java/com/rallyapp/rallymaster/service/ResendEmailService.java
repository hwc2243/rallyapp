package com.rallyapp.rallymaster.service;

import java.util.Map;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ResendEmailService {
  private static final Logger logger = LoggerFactory.getLogger(ResendEmailService.class);
  private final RestTemplate http;
  private final String apiKey;
  private final String from;

  public ResendEmailService(RestTemplate http,
      @Value("${rallymaster.resend.api-key:}") String apiKey,
      @Value("${rallymaster.resend.from:noreply@rallymaster.tigercraftsoftware.com}") String from) {
    this.http = http; this.apiKey = apiKey; this.from = from;
  }

  public void sendWelcome(String email, String organizationName) {
    if (apiKey.isBlank()) throw new IllegalStateException("RESEND_API_KEY is not configured.");
    HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(apiKey); headers.setContentType(MediaType.APPLICATION_JSON);
    String safeOrganization = escapeHtml(organizationName == null ? "your organization" : organizationName);
    var response = http.postForEntity("https://api.resend.com/emails", new HttpEntity<>(Map.of(
        "from", from, "to", List.of(email), "subject", "Welcome to RallyMaster",
        "html", "<p>You have been added to <strong>" + safeOrganization
            + "</strong> in RallyMaster.</p><p>Sign in at <a href=\"https://rallymaster.tigercraftsoftware.com\">RallyMaster</a> to get started.</p>"), headers), Map.class);
    if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null
        || response.getBody().get("id") == null) {
      throw new IllegalStateException("Resend did not accept the welcome email.");
    }
    logger.info("Queued RallyMaster welcome email through Resend: messageId={}, recipient={}",
        response.getBody().get("id"), email);
  }

  private static String escapeHtml(String value) {
    return value.replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\"", "&quot;");
  }
}
