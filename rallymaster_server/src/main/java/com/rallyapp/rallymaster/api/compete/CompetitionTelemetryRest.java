package com.rallyapp.rallymaster.api.compete;

import com.rallyapp.rallymaster.competition.CompetitionAuthenticationException;
import com.rallyapp.rallymaster.competition.CompetitionTelemetryException;
import com.rallyapp.rallymaster.competition.CompetitionTelemetryUploadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

/** Device-authenticated upload of raw checkpoint detection evidence. */
@RestController
@RequestMapping("/api/compete/routes")
public class CompetitionTelemetryRest {
  private static final Logger logger = LoggerFactory.getLogger(CompetitionTelemetryRest.class);
  private static final String AUTHORIZATION_HEADER = "Authorization";
  private final CompetitionTelemetryUploadService telemetryUploadService;

  public CompetitionTelemetryRest(CompetitionTelemetryUploadService telemetryUploadService) {
    this.telemetryUploadService = telemetryUploadService;
  }

  @PostMapping("/{routeId}/telemetry")
  public ResponseEntity<?> upload(
      @PathVariable Long routeId,
      @RequestHeader(name = AUTHORIZATION_HEADER, required = false) String authorization,
      @RequestBody CompetitionTelemetryUploadRequest request) {
    try {
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(telemetryUploadService.upload(routeId, authorization, request));
    } catch (CompetitionAuthenticationException ex) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    } catch (CompetitionTelemetryException ex) {
      logger.warn("Rejected competition telemetry upload for route {}: {}", routeId, ex.getMessage());
      // The mobile client needs a concise reason it can present to the user.
      // Do not expose a stack trace or any internal persistence details.
      return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
  }
}
