package com.rallyapp.rallymaster.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Security boundary for unauthenticated competitor onboarding. */
@Configuration
@Profile({"local", "keycloak", "production"})
public class CompetitionApiSecurityConfiguration {

  @Bean
  @Order(0)
  SecurityFilterChain competitionApiSecurityFilterChain(HttpSecurity http) throws Exception {
    return http
        .securityMatcher("/api/compete", "/api/compete/**")
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers(HttpMethod.GET, "/api/compete/events/discover").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/events/*/routes").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/routes/*/checkpoints").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/routes/*/package").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/routes/*/scoreboard").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/registrations/routes/*").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/registrations/routes/*/credential").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/compete/registrations/rallies/*/most-recent").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/authenticate").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/registrations").permitAll()
            .requestMatchers(HttpMethod.DELETE, "/api/compete/registrations/*").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/registrations/*/backup-pairing").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/registrations/backup-pairings/redeem").permitAll()
            .requestMatchers(HttpMethod.DELETE, "/api/compete/registrations/*/backup-device").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/routes/*/telemetry").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/routes/*/live-location").permitAll()
			.requestMatchers(HttpMethod.POST, "/api/compete/routes/*/sos").permitAll()
			.requestMatchers(HttpMethod.GET, "/api/compete/routes/*/sos").permitAll()
			.requestMatchers(HttpMethod.POST, "/api/compete/routes/*/sos/*/confirm").permitAll()
			.requestMatchers(HttpMethod.GET, "/api/compete/routes/*/alerts").permitAll()
			.requestMatchers(HttpMethod.POST, "/api/compete/routes/*/alerts/*/acknowledge").permitAll()
            // Competition devices authenticate at the application boundary with
            // X-Competition-Device-Id.  The result controller validates that the
            // device is registered for the active route before accepting data.
            .requestMatchers(HttpMethod.POST, "/api/compete/routes/*/results").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/compete/routes/*/backup-evidence").permitAll()
            .requestMatchers(HttpMethod.PUT, "/api/compete/routes/*/time-allowance-snapshot").permitAll()
            .anyRequest().denyAll())
        .build();
  }
}
