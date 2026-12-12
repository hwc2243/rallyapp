package com.rallyapp.rallymaster.controller;

import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.RallyDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.dto.RouteInstructionDTO;
import com.rallyapp.rallymaster.dto.RouteItemDTO;
import com.rallyapp.rallymaster.model.CheckpointCheckpointType;
import com.rallyapp.rallymaster.model.RouteItemItemType;
import com.rallyapp.rallymaster.model.RouteStatus;
import com.rallyapp.rallymaster.model.RouteInstructionInstructionType;
import com.rallyapp.rallymaster.competition.CompetitionAuthenticationService;
import com.rallyapp.rallymaster.competition.CompetitionIncidentService;
import com.rallyapp.rallymaster.competition.CompetitionAlertService;
import com.rallyapp.rallymaster.api.external.CompetitionAlertCreateRequest;
import com.rallyapp.rallymaster.competition.CompetitionResultsViewService;
import com.rallyapp.rallymaster.competition.CompetitionScoringResolutionService;
import com.rallyapp.rallymaster.competition.CompetitionScoreboardService;
import com.rallyapp.rallymaster.entity.RouteTimingPlanEntity;
import com.rallyapp.rallymaster.persistence.RallyConfigurationPersistence;
import com.rallyapp.rallymaster.persistence.RouteTimingPlanPersistence;
import com.rallyapp.rallymaster.persistence.RallyEntryPersistence;
import com.rallyapp.rallymaster.service.CheckpointService;
import com.rallyapp.rallymaster.service.RallyService;
import com.rallyapp.rallymaster.service.RouteInstructionService;
import com.rallyapp.rallymaster.service.RouteService;
import com.rallyapp.rallymaster.service.RouteTimingPlanCalculationService;
import com.rallyapp.rallymaster.service.ServiceException;
import com.rallyapp.rallymaster.spring.SessionContext;
import java.util.Collection;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

/** Browser workflow for planning routes belonging to the selected organization. */
@Controller
@RequestMapping("/rally/{rallyId}/routes")
public class RouteController {
  private final RallyService rallyService;
  private final RouteService routeService;
  private final RouteInstructionService routeInstructionService;
  private final CheckpointService checkpointService;
  private final RallyConfigurationPersistence rallyConfigurationPersistence;
  private final RouteTimingPlanCalculationService routeTimingPlanCalculationService;
  private final RouteTimingPlanPersistence routeTimingPlanPersistence;
  private final CompetitionAuthenticationService competitionAuthenticationService;
  private final CompetitionResultsViewService competitionResultsViewService;
  private final CompetitionScoringResolutionService competitionScoringResolutionService;
  private final CompetitionScoreboardService competitionScoreboardService;
  private final CompetitionIncidentService competitionIncidentService;
  private final CompetitionAlertService competitionAlertService;
  private final RallyEntryPersistence rallyEntryPersistence;

  public RouteController(
      RallyService rallyService,
      RouteService routeService,
      RouteInstructionService routeInstructionService,
      CheckpointService checkpointService,
      RallyConfigurationPersistence rallyConfigurationPersistence,
      RouteTimingPlanCalculationService routeTimingPlanCalculationService,
      RouteTimingPlanPersistence routeTimingPlanPersistence,
      CompetitionAuthenticationService competitionAuthenticationService,
      CompetitionResultsViewService competitionResultsViewService,
      CompetitionScoringResolutionService competitionScoringResolutionService,
      CompetitionScoreboardService competitionScoreboardService,
      CompetitionIncidentService competitionIncidentService,
      CompetitionAlertService competitionAlertService,
      RallyEntryPersistence rallyEntryPersistence) {
    this.rallyService = rallyService;
    this.routeService = routeService;
    this.routeInstructionService = routeInstructionService;
    this.checkpointService = checkpointService;
    this.rallyConfigurationPersistence = rallyConfigurationPersistence;
    this.routeTimingPlanCalculationService = routeTimingPlanCalculationService;
    this.routeTimingPlanPersistence = routeTimingPlanPersistence;
    this.competitionAuthenticationService = competitionAuthenticationService;
    this.competitionResultsViewService = competitionResultsViewService;
    this.competitionScoringResolutionService = competitionScoringResolutionService;
    this.competitionScoreboardService = competitionScoreboardService;
    this.competitionIncidentService = competitionIncidentService;
    this.competitionAlertService = competitionAlertService;
    this.rallyEntryPersistence = rallyEntryPersistence;
  }

  @GetMapping
  public String listRoutes(@PathVariable Long rallyId, ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    model.put("rally", rally);
    model.put("routes", routeService.findByRallyId(rallyId));
    return "route/list";
  }

  @GetMapping("/new")
  public String newRoute(@PathVariable Long rallyId, ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = latestRouteDefaults(rallyId);
    populateRouteForm(model, rally, route, formatStart(route));
    return "route/form";
  }

  @PostMapping
  public String createRoute(
      @PathVariable Long rallyId,
      @ModelAttribute("route") RouteDTO route,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String carZeroStartLocal,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String restartInterval,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String defaultPauseDuration,
      BindingResult bindingResult,
      ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    applySchedule(route, carZeroStartLocal, restartInterval, defaultPauseDuration, bindingResult);
    validateRoute(route, bindingResult);
    if (bindingResult.hasErrors()) {
      model.put("rally", rally);
      populateRouteForm(model, rally, route, carZeroStartLocal);
      return "route/form";
    }
    route.setName(route.getName().trim());
    route.setOrganizationId(currentOrganizationId());
    route.setRallyId(rallyId);
    route.setStatus(RouteStatus.PLAN);
    RouteDTO created = routeService.create(route);
    return "redirect:/rally/" + rallyId + "/routes/" + created.getId();
  }

  @GetMapping("/{routeId}/settings")
  public String editRoute(@PathVariable Long rallyId, @PathVariable Long routeId, ModelMap model)
      throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = route(rallyId, routeId);
    populateRouteForm(model, rally, route, formatStart(route));
    model.put("editing", true);
    model.put("formAction", "/rally/" + rallyId + "/routes/" + routeId);
    return "route/form";
  }

  @GetMapping("/{routeId}/copy")
  public String copyRouteForm(@PathVariable Long rallyId, @PathVariable Long routeId, ModelMap model)
      throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO source = route(rallyId, routeId);
    RouteDTO copy = new RouteDTO();
    copy.setName((source.getName() == null ? "Route" : source.getName()) + " Copy");
    copy.setDescription(source.getDescription());
    copy.setDefaultSpeed(source.getDefaultSpeed());
    copy.setRestartIntervalMillis(source.getRestartIntervalMillis());
    copy.setDefaultPauseDurationMillis(source.getDefaultPauseDurationMillis());
    copy.setTimeZone(source.getTimeZone());
    copy.setCarZeroStartEpochMillis(source.getCarZeroStartEpochMillis());
    copy.setMaximumCheckpointScore(source.getMaximumCheckpointScore());
    populateRouteForm(model, rally, copy, formatStart(copy));
    model.put("copying", true);
    model.put("sourceRouteId", routeId);
    return "route/form";
  }

  @PostMapping("/{routeId}/copy")
  public String copyRoute(@PathVariable Long rallyId, @PathVariable Long routeId,
      @ModelAttribute("route") RouteDTO submitted,
      @RequestParam(required = false) String carZeroStartLocal,
      @RequestParam(required = false) String restartInterval,
      @RequestParam(required = false) String defaultPauseDuration,
      BindingResult bindingResult, ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    applySchedule(submitted, carZeroStartLocal, restartInterval, defaultPauseDuration, bindingResult);
    validateRoute(submitted, bindingResult);
    if (bindingResult.hasErrors()) {
      populateRouteForm(model, rally, submitted, carZeroStartLocal);
      model.put("copying", true); model.put("sourceRouteId", routeId);
      return "route/form";
    }
    RouteDTO copied = routeService.copyRoute(routeId, submitted.getName().trim(), submitted.getDefaultSpeed());
    // Apply editable copied schedule fields after cloning the item graph.
    copied.setDescription(submitted.getDescription()); copied.setTimeZone(submitted.getTimeZone());
    copied.setCarZeroStartEpochMillis(submitted.getCarZeroStartEpochMillis());
    copied.setRestartIntervalMillis(submitted.getRestartIntervalMillis());
    copied.setDefaultPauseDurationMillis(submitted.getDefaultPauseDurationMillis());
    copied.setMaximumCheckpointScore(submitted.getMaximumCheckpointScore());
    routeService.update(copied);
    return "redirect:/rally/" + rallyId + "/routes/" + copied.getId();
  }

  @GetMapping("/{routeId}/view")
  public String viewRoute(@PathVariable Long rallyId, @PathVariable Long routeId, ModelMap model)
      throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = route(rallyId, routeId);
    populateRouteForm(model, rally, route, formatStart(route));
    return "route/view";
  }

  @PostMapping("/{routeId}/settings")
  public String updateRoute(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      @ModelAttribute("route") RouteDTO submitted,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String carZeroStartLocal,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String restartInterval,
      @org.springframework.web.bind.annotation.RequestParam(required = false) String defaultPauseDuration,
      BindingResult bindingResult,
      ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO existing = route(rallyId, routeId);
    if (existing.getStatus() == RouteStatus.ACTIVE || existing.getStatus() == RouteStatus.COMPLETED) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "An active or completed route cannot be changed.");
    }
    submitted.setId(existing.getId());
    submitted.setOrganizationId(existing.getOrganizationId());
    submitted.setRallyId(existing.getRallyId());
    submitted.setStatus(existing.getStatus());
    applySchedule(submitted, carZeroStartLocal, restartInterval, defaultPauseDuration, bindingResult);
    validateRoute(submitted, bindingResult);
    if (bindingResult.hasErrors()) {
      populateRouteForm(model, rally, submitted, carZeroStartLocal);
      model.put("editing", true);
      model.put("formAction", "/rally/" + rallyId + "/routes/" + routeId);
      return "route/form";
    }
    submitted.setName(submitted.getName().trim());
    routeService.update(submitted);
    return "redirect:/rally/" + rallyId + "/routes/" + routeId;
  }

  @PostMapping("/{routeId}/delete")
  public String deleteRoute(@PathVariable Long rallyId, @PathVariable Long routeId)
      throws ServiceException {
    route(rallyId, routeId);
    try {
      routeService.delete(routeId);
    } catch (ServiceException ex) {
      if (ex.getMessage() != null && ex.getMessage().contains("Only planning")) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
      }
      throw ex;
    }
    return "redirect:/rally/" + rallyId + "/routes";
  }

  private RouteDTO latestRouteDefaults(Long rallyId) throws ServiceException {
    var settings = rallyConfigurationPersistence.findFirstByRally_Id(rallyId);
    RouteDTO defaults = new RouteDTO();
    defaults.setTimeZone("America/New_York");
    defaults.setRestartIntervalMillis(0L);
    if (settings != null) {
      defaults.setDefaultSpeed(settings.getDefaultSpeed());
      defaults.setRestartIntervalMillis(settings.getDefaultRestartIntervalMillis());
      defaults.setDefaultPauseDurationMillis(settings.getDefaultPauseDurationMillis());
    }
    return routeService.findByRallyId(rallyId).stream()
        .max(Comparator.comparing(RouteDTO::getId, Comparator.nullsLast(Comparator.naturalOrder())))
        .map(source -> {
          // A previous route supplies route-specific schedule values, but
          // rally defaults remain the source for speed/restart/pause.
          defaults.setTimeZone(source.getTimeZone());
          defaults.setCarZeroStartEpochMillis(source.getCarZeroStartEpochMillis());
          defaults.setMaximumCheckpointScore(source.getMaximumCheckpointScore());
          if (settings == null || settings.getDefaultSpeed() == null) {
            defaults.setDefaultSpeed(source.getDefaultSpeed());
          }
          if (settings == null || settings.getDefaultRestartIntervalMillis() == null) {
            defaults.setRestartIntervalMillis(source.getRestartIntervalMillis());
          }
          if (settings == null || settings.getDefaultPauseDurationMillis() == null) {
            defaults.setDefaultPauseDurationMillis(source.getDefaultPauseDurationMillis());
          }
          return defaults;
        }).orElse(defaults);
  }

  private void applySchedule(RouteDTO route, String localStart, String restartInterval,
      String defaultPauseDuration, BindingResult errors) {
    if (route.getTimeZone() == null || route.getTimeZone().isBlank()) {
      errors.rejectValue("timeZone", "required", "A time zone is required.");
      return;
    }
    try {
      ZoneId zone = ZoneId.of(route.getTimeZone());
      if (localStart == null || localStart.isBlank()) {
        errors.reject("carZeroStart", "A car-zero start time is required.");
      } else {
        route.setCarZeroStartEpochMillis(LocalDateTime.parse(localStart).atZone(zone).toInstant().toEpochMilli());
      }
    } catch (RuntimeException ex) {
      errors.reject("schedule", "Enter a valid time zone and car-zero start time.");
    }
    applyDuration(restartInterval, "restartInterval", route::setRestartIntervalMillis, errors);
    applyDuration(defaultPauseDuration, "defaultPauseDuration", route::setDefaultPauseDurationMillis, errors);
  }

  private void applyDuration(String value, String field,
      java.util.function.Consumer<Long> target, BindingResult errors) {
    if (value == null || value.isBlank()) {
      target.accept(null);
      return;
    }
    try {
      String[] parts = value.trim().split(":");
      if (parts.length != 2) throw new IllegalArgumentException();
      long minutes = Long.parseLong(parts[0]);
      long seconds = Long.parseLong(parts[1]);
      if (minutes < 0 || seconds < 0 || seconds >= 60) throw new IllegalArgumentException();
      target.accept((minutes * 60 + seconds) * 1000);
    } catch (RuntimeException ex) {
      errors.rejectValue(field, "duration", "Enter a duration as mm:ss.");
    }
  }

  private void populateRouteForm(ModelMap model, RallyDTO rally, RouteDTO route, String localStart) {
    model.put("rally", rally);
    model.put("route", route);
    model.put("carZeroStartLocal", localStart);
    model.put("restartInterval", formatDuration(route.getRestartIntervalMillis()));
    model.put("defaultPauseDuration", formatDuration(route.getDefaultPauseDurationMillis()));
  }

  private String formatDuration(Long millis) {
    if (millis == null) return "";
    long seconds = millis / 1000;
    return "%d:%02d".formatted(seconds / 60, seconds % 60);
  }

  private String formatStart(RouteDTO route) {
    if (route.getCarZeroStartEpochMillis() == null) return "";
    try {
      ZoneId zone = ZoneId.of(route.getTimeZone());
      return LocalDateTime.ofInstant(Instant.ofEpochMilli(route.getCarZeroStartEpochMillis()), zone).toString();
    } catch (RuntimeException ex) {
      return "";
    }
  }

  /** The browser equivalent of the mobile route-actions screen. */
  @GetMapping("/{routeId}")
  public String actions(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = route(rallyId, routeId);
    model.put("rally", rally);
    model.put("route", route);
    model.put("hasTimingPlan", hasTimingPlan(route));
    model.put("eventPasswordConfigured", competitionAuthenticationService.hasEventPassword(rallyId));
    model.put("incidents", competitionIncidentService.incidentsForRoute(
        currentOrganizationId(), routeId));
    model.put("alerts", competitionAlertService.organizerAlerts(currentOrganizationId(), routeId));
    model.put("alertRecipients", rallyEntryPersistence.findByOrganizationIdAndRoute_Id(
        currentOrganizationId(), routeId));
    return "route/actions";
  }

  @PostMapping("/{routeId}/alerts")
  public String createAlert(@PathVariable Long rallyId, @PathVariable Long routeId,
      @RequestParam String alertType, @RequestParam String message,
      @RequestParam String targetAudience,
      @RequestParam(required = false) List<Long> rallyEntryIds,
      RedirectAttributes redirect) throws ServiceException {
    try {
      var user = SessionContext.getCurrentUser();
      competitionAlertService.create(currentOrganizationId(), user == null ? null : user.getId(), routeId,
          new CompetitionAlertCreateRequest(alertType, message,
              "ALL".equals(targetAudience) ? List.of() : rallyEntryIds));
      redirect.addFlashAttribute("success", "Route alert sent.");
    } catch (SecurityException | IllegalArgumentException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  @PostMapping("/{routeId}/alerts/{alertId}/cancel")
  public String cancelAlert(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long alertId, RedirectAttributes redirect) throws ServiceException {
    try {
      var user = SessionContext.getCurrentUser();
      boolean cancelled = competitionAlertService.cancel(currentOrganizationId(),
          user == null ? null : user.getId(), routeId, alertId);
      redirect.addFlashAttribute(cancelled ? "success" : "error",
          cancelled ? "Route alert cancelled." : "Route alert was not found.");
    } catch (SecurityException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  @PostMapping("/{routeId}/incidents/{incidentId}/acknowledge")
  public String acknowledgeIncident(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long incidentId, RedirectAttributes redirect) throws ServiceException {
    try {
      var user = SessionContext.getCurrentUser();
      boolean acknowledged = competitionIncidentService.acknowledge(currentOrganizationId(),
          user == null ? null : user.getId(), user == null ? null : user.getFirstName(),
          user == null ? null : user.getLastName(), routeId, incidentId);
      redirect.addFlashAttribute(acknowledged ? "success" : "error",
          acknowledged ? "SOS acknowledged." : "SOS incident was not found.");
    } catch (SecurityException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  @PostMapping("/{routeId}/incidents/{incidentId}/resolve")
  public String resolveIncident(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long incidentId, @RequestParam String resolutionMessage,
      RedirectAttributes redirect) throws ServiceException {
    try {
      var user = SessionContext.getCurrentUser();
      boolean resolved = competitionIncidentService.resolve(currentOrganizationId(),
          user == null ? null : user.getId(), routeId, incidentId, resolutionMessage);
      redirect.addFlashAttribute(resolved ? "success" : "error",
          resolved ? "SOS resolved; the competitor must confirm the response." : "SOS incident was not found.");
    } catch (SecurityException | IllegalArgumentException | IllegalStateException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  /** Editable planner table; map planning remains exclusive to the mobile app. */
  @GetMapping("/{routeId}/items")
  public String listItems(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = route(rallyId, routeId);
    model.put("rally", rally);
    model.put("route", route);
    model.put("items", orderedItems(routeId));
    return "route/items";
  }

  @PostMapping("/{routeId}/timing-plan")
  public String calculateTimingPlan(@PathVariable Long rallyId, @PathVariable Long routeId,
      RedirectAttributes redirect) throws ServiceException {
    route(rallyId, routeId);
    try {
      routeTimingPlanCalculationService.calculateForRoute(routeId);
      redirect.addFlashAttribute("success", "Timing plan calculated.");
    } catch (ServiceException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  @GetMapping("/{routeId}/timing-plan")
  public String viewTimingPlan(@PathVariable Long rallyId, @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = route(rallyId, routeId);
    RouteTimingPlanEntity plan = routeTimingPlanPersistence
        .findFirstByOrganizationIdAndRouteId(route.getOrganizationId(), routeId);
    model.put("rally", rally);
    model.put("route", route);
    if (plan != null) {
      ZoneId zone = ZoneId.of(route.getTimeZone());
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(zone);
      var configuration = rallyConfigurationPersistence.findFirstByRally_Id(rallyId);
      Double speed = route.getDefaultSpeed() != null ? route.getDefaultSpeed()
          : configuration == null ? null : configuration.getDefaultSpeed();
      boolean rallySpeed = route.getDefaultSpeed() != null;
      var timingPoints = new ArrayList<TimingPointView>();
      for (var point : plan.getPoints().stream()
          .sorted(Comparator.comparing(point -> point.getRouteItem().getPosition(),
              Comparator.nullsLast(Comparator.naturalOrder())))
          .toList()) {
        timingPoints.add(timingPointView(point, formatter.format(
            Instant.ofEpochMilli(point.getCarZeroIdealArrivalEpochMillis())), speed, rallySpeed));
        if (point.getRouteItem() instanceof com.rallyapp.rallymaster.entity.RouteInstructionEntity instruction) {
          if (instruction.getSpeedMode()
              == com.rallyapp.rallymaster.model.RouteInstructionSpeedMode.RALLY_SPEED) {
            speed = route.getDefaultSpeed();
            rallySpeed = true;
          } else if ((instruction.getSpeedMode()
              == com.rallyapp.rallymaster.model.RouteInstructionSpeedMode.CUSTOM
              || instruction.getSpeedMode() == null) && instruction.getSpeed() != null) {
            speed = instruction.getSpeed();
            rallySpeed = false;
          }
        }
      }
      model.put("timingPoints", timingPoints);
    }
    return "route/timing-plan";
  }

  /** Live server-authoritative standings, including teams that have not scored yet. */
  @GetMapping("/{routeId}/results")
  public String viewResults(@PathVariable Long rallyId, @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    model.put("rally", rally(rallyId));
    model.put("route", route(rallyId, routeId));
    model.put("results", competitionResultsViewService.viewForRoute(routeId));
    model.put("scoreboard", competitionScoreboardService.organizerReviewView(routeId));
    return "route/results";
  }

  @GetMapping("/{routeId}/scoreboard")
  public String scoreboard(@PathVariable Long rallyId, @PathVariable Long routeId, ModelMap model)
      throws ServiceException {
    model.put("rally", rally(rallyId));
    model.put("route", route(rallyId, routeId));
    model.put("scoreboard", competitionScoreboardService.organizerView(routeId));
    return "route/scoreboard";
  }

  @PostMapping("/{routeId}/results/{resultId}/resolution/clear")
  public String clearResultResolution(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long resultId, RedirectAttributes redirect) throws ServiceException {
    route(rallyId, routeId);
    competitionScoringResolutionService.clear(routeId, resultId);
    redirect.addFlashAttribute("success", "Resolution cleared; server calculation restored.");
    return "redirect:/rally/" + rallyId + "/routes/" + routeId + "/results";
  }

  @PostMapping("/{routeId}/results/{resultId}/resolution")
  public String resolveResult(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long resultId, @RequestParam String decision,
      @RequestParam(required = false) Long manualPoints,
      @RequestParam(required = false) String manualResult,
      @RequestParam(required = false) String reason, RedirectAttributes redirect) throws ServiceException {
    route(rallyId, routeId);
    try {
      competitionScoringResolutionService.resolve(routeId, resultId,
          new com.rallyapp.rallymaster.api.external.CompetitionCheckpointResolutionRequest(
              decision, manualPoints, manualResult, reason));
      redirect.addFlashAttribute("success", "Scoring decision recorded.");
    } catch (IllegalArgumentException | IllegalStateException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/rally/" + rallyId + "/routes/" + routeId + "/results";
  }

  @PostMapping("/{routeId}/results/finalize")
  public String finalizeResults(@PathVariable Long rallyId, @PathVariable Long routeId,
      RedirectAttributes redirect) throws ServiceException {
    route(rallyId, routeId);
    try {
      competitionScoringResolutionService.finalizeRoute(routeId);
      redirect.addFlashAttribute("success", "Results finalized. The route is complete.");
    } catch (IllegalStateException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/rally/" + rallyId + "/routes/" + routeId + "/results";
  }

  @PostMapping("/{routeId}/checkpoints/{checkpointId}/drop")
  public String dropCheckpoint(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long checkpointId, @RequestParam String reason, RedirectAttributes redirect)
      throws ServiceException {
    route(rallyId, routeId);
    try {
      competitionScoringResolutionService.dropControl(routeId, checkpointId, reason);
      redirect.addFlashAttribute("success", "Timed control dropped for every competitor.");
    } catch (IllegalArgumentException | IllegalStateException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/rally/" + rallyId + "/routes/" + routeId + "/results";
  }

  @PostMapping("/{routeId}/publish")
  public String publish(@PathVariable Long rallyId, @PathVariable Long routeId,
      @RequestParam(required = false) String eventPassword, RedirectAttributes redirect)
      throws ServiceException {
    route(rallyId, routeId);
    try {
      competitionAuthenticationService.publish(routeId, eventPassword);
      redirect.addFlashAttribute("success", "Route published and available to competitors.");
    } catch (ServiceException ex) {
      redirect.addFlashAttribute("error", ex.getMessage());
    }
    return redirectToActions(rallyId, routeId);
  }

  @GetMapping("/{routeId}/items/new")
  public String chooseItemType(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    populateRoute(model, rallyId, routeId);
    model.put("checkpointAllowed", checkpointAllowed(routeId));
    return "route/item-choice";
  }

  @GetMapping("/{routeId}/items/nri/new")
  public String newInstruction(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    populateRoute(model, rallyId, routeId);
    RouteInstructionDTO instruction = new RouteInstructionDTO();
    instruction.setInstructionType(RouteInstructionInstructionType.STANDARD);
    model.put("routeInstruction", instruction);
    model.put("instructionTypes", allowedInstructionTypes(routeId));
    return "route/nri-form";
  }

  @PostMapping("/{routeId}/items/nri")
  public String createInstruction(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      @ModelAttribute("routeInstruction") RouteInstructionDTO instruction,
      BindingResult bindingResult,
      ModelMap model) throws ServiceException {
    ensurePlanning(rallyId, routeId);
    validateInstruction(instruction, bindingResult);
    if (instruction.getId() == null && !allowedInstructionTypes(routeId).contains(instruction.getInstructionType())) {
      bindingResult.rejectValue("instructionType", "invalid", "That NRI type is not available until the matching begin/end state changes.");
    }
    if (bindingResult.hasErrors()) {
      populateRoute(model, rallyId, routeId);
      model.put("instructionTypes", allowedInstructionTypes(routeId));
      return "route/nri-form";
    }
    if (instruction.getId() == null) {
      routeService.invalidateTimingPlan(routeId);
      applyNewItemContext(instruction, routeId);
      instruction.setItemType(RouteItemItemType.NRI);
      instruction.setInstructionNumber(nextInstructionNumber(routeId));
      routeInstructionService.create(instruction);
    } else {
      routeService.invalidateTimingPlan(routeId);
      RouteInstructionDTO existing = instruction(routeId, instruction.getId());
      applyExistingItemContext(instruction, existing, routeId);
      routeInstructionService.update(instruction);
    }
    return redirectToItems(rallyId, routeId);
  }

  @GetMapping("/{routeId}/items/nri/{itemId}/edit")
  public String editInstruction(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      @PathVariable Long itemId,
      ModelMap model) throws ServiceException {
    populateRoute(model, rallyId, routeId);
    model.put("routeInstruction", instruction(routeId, itemId));
    model.put("instructionTypes", RouteInstructionInstructionType.values());
    return "route/nri-form";
  }

  @GetMapping("/{routeId}/items/checkpoint/new")
  public String newCheckpoint(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      ModelMap model) throws ServiceException {
    populateRoute(model, rallyId, routeId);
    if (!checkpointAllowed(routeId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Checkpoints cannot be added while a free zone or transit is open.");
    model.put("checkpoint", new CheckpointDTO());
    model.put("checkpointTypes", availableCheckpointTypes(routeId));
    return "route/checkpoint-form";
  }

  @PostMapping("/{routeId}/items/checkpoint")
  public String createCheckpoint(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      @ModelAttribute("checkpoint") CheckpointDTO checkpoint,
      BindingResult bindingResult,
      ModelMap model) throws ServiceException {
    ensurePlanning(rallyId, routeId);
    if (checkpoint.getId() == null && !checkpointAllowed(routeId)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Checkpoints cannot be added while a free zone or transit is open.");
    }
    if (checkpoint.getCheckpointType() == CheckpointCheckpointType.START) {
      checkpoint.setHeading(null);
    }
    validateCheckpoint(checkpoint, bindingResult);
    if (bindingResult.hasErrors()) {
      populateCheckpointForm(model, rallyId, routeId);
      return "route/checkpoint-form";
    }
    if (checkpoint.getId() == null) {
      routeService.invalidateTimingPlan(routeId);
      applyNewItemContext(checkpoint, routeId);
      checkpoint.setItemType(RouteItemItemType.CHECKPOINT);
      checkpoint.setCheckpointNumber(nextCheckpointNumber(routeId));
      checkpointService.create(checkpoint);
    } else {
      routeService.invalidateTimingPlan(routeId);
      CheckpointDTO existing = checkpoint(routeId, checkpoint.getId());
      applyExistingItemContext(checkpoint, existing, routeId);
      checkpointService.update(checkpoint);
    }
    return redirectToItems(rallyId, routeId);
  }

  @PostMapping("/{routeId}/items/{itemId}/delete")
  public String deleteItem(@PathVariable Long rallyId, @PathVariable Long routeId,
      @PathVariable Long itemId, RedirectAttributes redirect) throws ServiceException {
    ensurePlanning(rallyId, routeId);
    RouteItemDTO item = orderedItems(routeId).stream()
        .filter(candidate -> itemId.equals(candidate.getId()))
        .findFirst().orElseThrow(() -> notFound("Route item"));
    routeService.invalidateTimingPlan(routeId);
    if (item instanceof RouteInstructionDTO) {
      routeInstructionService.delete(itemId);
    } else if (item instanceof CheckpointDTO) {
      checkpointService.delete(itemId);
    } else {
      throw notFound("Route item");
    }
    renumberItems(routeId);
    redirect.addFlashAttribute("success", "Route item deleted. The remaining items were renumbered.");
    return redirectToItems(rallyId, routeId);
  }

  @GetMapping("/{routeId}/items/checkpoint/{itemId}/edit")
  public String editCheckpoint(
      @PathVariable Long rallyId,
      @PathVariable Long routeId,
      @PathVariable Long itemId,
      ModelMap model) throws ServiceException {
    populateCheckpointForm(model, rallyId, routeId);
    CheckpointDTO checkpoint = checkpoint(routeId, itemId);
    model.put("checkpoint", checkpoint);
    if (checkpoint.getCheckpointType() == CheckpointCheckpointType.START) {
      model.put("checkpointTypes", java.util.List.of(CheckpointCheckpointType.START));
    }
    return "route/checkpoint-form";
  }

  private RallyDTO rally(Long rallyId) throws ServiceException {
    RallyDTO rally = rallyService.get(rallyId);
    if (rally == null) throw notFound("Rally");
    return rally;
  }

  private RouteDTO route(Long rallyId, Long routeId) throws ServiceException {
    RallyDTO rally = rally(rallyId);
    RouteDTO route = routeService.get(routeId);
    if (route == null || !rally.getId().equals(route.getRallyId())) throw notFound("Route");
    return route;
  }

  private RouteDTO ensurePlanning(Long rallyId, Long routeId) throws ServiceException {
    RouteDTO route = route(rallyId, routeId);
    if (route.getStatus() != RouteStatus.PLAN) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Published or completed routes cannot be changed.");
    }
    return route;
  }

  private boolean hasTimingPlan(RouteDTO route) {
    return routeTimingPlanPersistence.findFirstByOrganizationIdAndRouteId(
        route.getOrganizationId(), route.getId()) != null;
  }

  private RouteInstructionDTO instruction(Long routeId, Long itemId) throws ServiceException {
    RouteInstructionDTO instruction = routeInstructionService.get(itemId);
    if (instruction == null || !routeId.equals(instruction.getRouteId())) throw notFound("Route instruction");
    return instruction;
  }

  private CheckpointDTO checkpoint(Long routeId, Long itemId) throws ServiceException {
    CheckpointDTO checkpoint = checkpointService.get(itemId);
    if (checkpoint == null || !routeId.equals(checkpoint.getRouteId())) throw notFound("Checkpoint");
    return checkpoint;
  }

  private Collection<RouteItemDTO> orderedItems(Long routeId) throws ServiceException {
    return routeService.getItems(routeId).stream()
        .sorted(Comparator.comparing(RouteItemDTO::getPosition, Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private void populateRoute(ModelMap model, Long rallyId, Long routeId) throws ServiceException {
    model.put("rally", rally(rallyId));
    model.put("route", route(rallyId, routeId));
  }

  private void populateCheckpointForm(ModelMap model, Long rallyId, Long routeId) throws ServiceException {
    populateRoute(model, rallyId, routeId);
    model.put("checkpointTypes", availableCheckpointTypes(routeId));
  }

  private Collection<CheckpointCheckpointType> availableCheckpointTypes(Long routeId) {
    boolean hasStart = !checkpointService
        .findByRouteId(routeId)
        .stream()
        .filter(checkpoint -> !Boolean.TRUE.equals(checkpoint.getDeleted()))
        .filter(checkpoint -> checkpoint.getCheckpointType() == CheckpointCheckpointType.START)
        .toList()
        .isEmpty();
    return java.util.Arrays.stream(CheckpointCheckpointType.values())
        .filter(type -> type != CheckpointCheckpointType.START || !hasStart)
        .toList();
  }

  private Collection<RouteInstructionInstructionType> allowedInstructionTypes(Long routeId) throws ServiceException {
    RouteInstructionInstructionType open = null;
    for (RouteItemDTO item : orderedItems(routeId)) {
      if (!(item instanceof RouteInstructionDTO instruction)) continue;
      RouteInstructionInstructionType type = instruction.getInstructionType();
      if (type == RouteInstructionInstructionType.BEGIN_FREE_ZONE || type == RouteInstructionInstructionType.BEGIN_TRANSIT) open = type;
      if (type == RouteInstructionInstructionType.END_FREE_ZONE && open == RouteInstructionInstructionType.BEGIN_FREE_ZONE) open = null;
      if (type == RouteInstructionInstructionType.END_TRANSIT && open == RouteInstructionInstructionType.BEGIN_TRANSIT) open = null;
    }
    if (open == RouteInstructionInstructionType.BEGIN_FREE_ZONE) return java.util.List.of(RouteInstructionInstructionType.STANDARD, RouteInstructionInstructionType.END_FREE_ZONE);
    if (open == RouteInstructionInstructionType.BEGIN_TRANSIT) return java.util.List.of(RouteInstructionInstructionType.STANDARD, RouteInstructionInstructionType.END_TRANSIT);
    return java.util.List.of(RouteInstructionInstructionType.STANDARD, RouteInstructionInstructionType.BEGIN_FREE_ZONE, RouteInstructionInstructionType.BEGIN_TRANSIT);
  }

  private boolean checkpointAllowed(Long routeId) throws ServiceException {
    return allowedInstructionTypes(routeId).size() == 3;
  }

  private void applyNewItemContext(RouteItemDTO item, Long routeId) throws ServiceException {
    item.setRouteId(routeId);
    item.setOrganizationId(currentOrganizationId());
    item.setPosition(nextPosition(routeId));
    item.setDeleted(false);
  }

  private void applyExistingItemContext(
      RouteItemDTO item, RouteItemDTO existing, Long routeId) {
    item.setRouteId(routeId);
    item.setOrganizationId(currentOrganizationId());
    item.setPosition(existing.getPosition());
    item.setDeleted(existing.getDeleted());
    item.setItemType(existing.getItemType());
    if (item instanceof RouteInstructionDTO instruction
        && existing instanceof RouteInstructionDTO existingInstruction) {
      instruction.setInstructionNumber(existingInstruction.getInstructionNumber());
    }
    if (item instanceof CheckpointDTO checkpoint && existing instanceof CheckpointDTO existingCheckpoint) {
      checkpoint.setCheckpointNumber(existingCheckpoint.getCheckpointNumber());
    }
  }

  private Long nextPosition(Long routeId) throws ServiceException {
    return orderedItems(routeId).stream()
        .map(RouteItemDTO::getPosition)
        .filter(position -> position != null)
        .max(Long::compareTo)
        .orElse(0L) + 1;
  }

  private Long nextInstructionNumber(Long routeId) throws ServiceException {
    return orderedItems(routeId).stream()
        .filter(RouteInstructionDTO.class::isInstance)
        .map(RouteInstructionDTO.class::cast)
        .map(RouteInstructionDTO::getInstructionNumber)
        .filter(number -> number != null)
        .max(Long::compareTo)
        .orElse(0L) + 1;
  }

  private Long nextCheckpointNumber(Long routeId) throws ServiceException {
    return orderedItems(routeId).stream()
        .filter(CheckpointDTO.class::isInstance)
        .map(CheckpointDTO.class::cast)
        .map(CheckpointDTO::getCheckpointNumber)
        .filter(number -> number != null)
        .max(Long::compareTo)
        .orElse(0L) + 1;
  }

  /** Keeps display/order numbers canonical after a planner removes an item. */
  private void renumberItems(Long routeId) throws ServiceException {
    long position = 1L;
    long instructionNumber = 1L;
    long checkpointNumber = 1L;
    for (RouteItemDTO item : orderedItems(routeId)) {
      item.setPosition(position++);
      if (item instanceof RouteInstructionDTO instruction) {
        instruction.setInstructionNumber(instructionNumber++);
        routeInstructionService.update(instruction);
      } else if (item instanceof CheckpointDTO checkpoint) {
        checkpoint.setCheckpointNumber(checkpointNumber++);
        checkpointService.update(checkpoint);
      }
    }
  }

  private Long currentOrganizationId() {
    if (SessionContext.getCurrentOrganization() == null) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Select an organization first.");
    }
    return SessionContext.getCurrentOrganization().getId();
  }

  private static String redirectToItems(Long rallyId, Long routeId) {
    return "redirect:/rally/" + rallyId + "/routes/" + routeId + "/items";
  }

  private static String redirectToActions(Long rallyId, Long routeId) {
    return "redirect:/rally/" + rallyId + "/routes/" + routeId;
  }

  private static ResponseStatusException notFound(String type) {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, type + " was not found.");
  }

  private static void validateRoute(RouteDTO route, BindingResult bindingResult) {
    if (blank(route.getName())) bindingResult.rejectValue("name", "required", "A route name is required.");
    if (route.getMaximumCheckpointScore() == null) {
      bindingResult.rejectValue("maximumCheckpointScore", "required", "A maximum checkpoint score is required.");
    } else if (route.getMaximumCheckpointScore() < 0) {
      bindingResult.rejectValue("maximumCheckpointScore", "invalid", "Maximum checkpoint score cannot be negative.");
    }
    if (route.getDefaultSpeed() != null && route.getDefaultSpeed() < 0) {
      bindingResult.rejectValue("defaultSpeed", "invalid", "Default speed cannot be negative.");
    }
  }

  private static void validateInstruction(RouteInstructionDTO item, BindingResult bindingResult) {
    validateDistance(item, bindingResult);
    validateOptionalCoordinates(item, bindingResult);
    if (item.getInstructionType() == null) bindingResult.rejectValue("instructionType", "required", "An NRI type is required.");
    if (item.getSpeed() != null && item.getSpeed() < 0) bindingResult.rejectValue("speed", "invalid", "Speed cannot be negative.");
    if (item.getPauseDurationMillis() != null && item.getPauseDurationMillis() < 0) bindingResult.rejectValue("pauseDurationMillis", "invalid", "Pause cannot be negative.");
    if (item.getInstructionType() == RouteInstructionInstructionType.END_TRANSIT && item.getTransitDurationMillis() == null) bindingResult.rejectValue("transitDurationMillis", "required", "Transit duration is required at End Transit.");
  }

  private static void validateCheckpoint(CheckpointDTO item, BindingResult bindingResult) {
    validateDistance(item, bindingResult);
    if (item.getLatitude() == null) bindingResult.rejectValue("latitude", "required", "Latitude is required.");
    if (item.getLongitude() == null) bindingResult.rejectValue("longitude", "required", "Longitude is required.");
    validateCoordinateRanges(item, bindingResult);
    if (item.getCheckpointType() == null) {
      bindingResult.rejectValue("checkpointType", "required", "A checkpoint type is required.");
    }
  }

  private static void validateDistance(RouteItemDTO item, BindingResult bindingResult) {
    if (item.getDistance() == null) {
      bindingResult.rejectValue("distance", "required", "Mileage is required.");
    } else if (item.getDistance() < 0) {
      bindingResult.rejectValue("distance", "invalid", "Mileage cannot be negative.");
    }
  }

  private static void validateOptionalCoordinates(RouteItemDTO item, BindingResult bindingResult) {
    if (item.getLatitude() != null || item.getLongitude() != null) {
      if (item.getLatitude() == null) bindingResult.rejectValue("latitude", "required", "Latitude is required when longitude is supplied.");
      if (item.getLongitude() == null) bindingResult.rejectValue("longitude", "required", "Longitude is required when latitude is supplied.");
    }
    validateCoordinateRanges(item, bindingResult);
  }

  private static void validateCoordinateRanges(RouteItemDTO item, BindingResult bindingResult) {
    if (item.getLatitude() != null && (item.getLatitude() < -90 || item.getLatitude() > 90)) {
      bindingResult.rejectValue("latitude", "invalid", "Latitude must be between -90 and 90.");
    }
    if (item.getLongitude() != null && (item.getLongitude() < -180 || item.getLongitude() > 180)) {
      bindingResult.rejectValue("longitude", "invalid", "Longitude must be between -180 and 180.");
    }
  }

  private static boolean blank(String value) {
    return value == null || value.isBlank();
  }

  private static TimingPointView timingPointView(
      com.rallyapp.rallymaster.entity.RouteTimingPointEntity point, String arrival, Double speed,
      boolean rallySpeed) {
    var item = point.getRouteItem();
    String label;
    String pause = "—";
    if (item instanceof com.rallyapp.rallymaster.entity.RouteInstructionEntity instruction) {
      label = "NRI " + instruction.getInstructionNumber();
      if (instruction.getPauseDurationMillis() != null) {
        pause = (instruction.getPauseDurationMillis() / 1000) + " sec";
      }
    } else if (item instanceof com.rallyapp.rallymaster.entity.CheckpointEntity checkpoint) {
      label = "CP " + checkpoint.getCheckpointNumber();
    } else {
      label = item.getItemType().name();
    }
    return new TimingPointView(label, item.getDistance(), arrival,
        speed == null ? null : speed + (rallySpeed ? " (Rally Speed)" : ""), pause);
  }

  /** Presentation data deliberately avoids exposing persistence entities to the template. */
  public record TimingPointView(String item, Double distance, String arrival, String speed, String pause) {}
}
