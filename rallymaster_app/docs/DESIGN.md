# RallyMaster — Technical Design

## System boundary

`rallymaster_app` is the authenticated organizer-facing Flutter client for
`rallymaster_server`. It is separate from `rallymaster_compete`: this app
creates and operates the event; Compete runs the competitor's downloaded,
immutable route package.

```text
Keycloak
  -> Flutter OIDC sign-in / refresh token / biometric re-entry
  -> RallyMaster App
       -> authenticated external REST API
            -> RallyMaster Server
                 -> PostgreSQL + timing/scoring services
```

## Application architecture

The application is intentionally organized around lightweight screens,
generated providers, and explicit session context rather than a global
repository abstraction.

| Area | Key code | Responsibility |
| --- | --- | --- |
| Session | `models/app_session.dart`, `main.dart` | User, organization, membership, rally, route, and selected route items. |
| API transport | `network/service_builder_http_client.dart` | Adds bearer token and invokes generated REST providers. |
| Tenant propagation | `providers/tenant_discriminator_provider.dart` | Adds selected `organizationId` to multitenant calls. |
| Generated providers | `providers/base/*`, provider subclasses | CRUD and generated endpoint calls; subclasses hold application-specific behavior. |
| Selection | `select_organization_screen.dart`, `select_rally_screen.dart`, `select_route_screen.dart` | Establish planning context. |
| Planning | `plan_screen.dart`, `widgets/plan_component.dart`, `widgets/rally_map.dart`, `route_items_table.dart` | Location-aware route construction and local editing. |
| Route actions | `route_actions_screen.dart` | Planning, timing, publishing, operations, and review entry points. |
| Competition operations | competitors, telemetry, scoreboard, and results screens | Organizer event monitoring and scoring resolution. |
| Shared device behavior | `session_lock_controller.dart`, `session_lock_overlay.dart`, `rally_lib` | Biometrics, location/odometer, and PrecisionDrive. |

## Session and authentication lifecycle

1. Start OIDC authentication against Keycloak if no usable credential exists.
2. Store refreshed credentials in secure storage.
3. Retrieve `me`, then the organization memberships.
4. Require organization selection before organization-scoped work.
5. Inject the selected organization ID through
   `TenantDiscriminatorProvider` for every multitenant external API request.
6. When the app returns from background after the protection grace period,
   present biometric authentication before exposing the active session.

The session model keeps the current planning selection in memory. Long-lived
server source of truth remains the REST API; route planning uses an explicit
Save operation rather than silently writing every map/table edit.

## Domain model

```text
Organization
  └─ Rally
      ├─ RallyConfiguration
      └─ Route
          ├─ RouteItem (abstract, canonical position)
          │   ├─ RouteInstruction (NRI number/type/speed/pause)
          │   └─ Checkpoint (CP number/type/location/heading)
          ├─ RouteTimingPlan
          │   └─ RouteTimingPoint
          ├─ RallyEntry (competitor/team)
          ├─ CompetitorCheckpointResult / resolution / backup evidence
          └─ CompetitorTelemetry / telemetry data
```

`RouteItem.position` is the canonical route order. `instructionNumber` and
`checkpointNumber` are independently maintained contiguous sequences. A
planner operation that adds, removes, or reorders an item recomputes all three
values before saving.

## Rally and route setup

`CreateRallyScreen` and `RallyRouteDetailsScreen` manage rally fields and
rally configuration. Distance unit, scoring unit, and car-start interval are
rally-wide. Default speed, restart interval, and pause are copied to a new
route as starting values.

`CreateRouteScreen` supports create, edit, and copy. Copy uses the same form
as creation, prepopulates source values, and delegates cloning the route item
graph to the server. Route edit/delete is constrained by route state.

Route lifecycle controls available UI:

| State | UI behavior |
| --- | --- |
| `PLAN` | Plan, Test Drive, timing-plan calculation, edit, and publish allowed. |
| `ACTIVE` | Competitors, scoreboards, and review available; Plan/Test Drive disabled. |
| `COMPLETED` | Historical viewing and scoring review; no planning/test drive. |

## Planning design

### Composition

`PlanScreen` splits a reusable `RallyMap` and `PlanComponent`. The latter
contains planner controls, `RouteItemsTable`, and an odometer/mileage display.
The same table can be reused by non-map route views.

The map and table share selected item identity:

```text
table tap      -> select route item -> center map on item
marker tap     -> select route item -> scroll table row into view
manual map pan -> stop following GPS
recenter tap   -> resume following GPS
```

The map uses labels `NRI n` and `CP n`, distinct marker styles, zoom controls,
and a persistent north-up compass/reorientation control.

### Local planning state

Route items are loaded once when route selection completes and backed by
`RouteItemDisplay` objects. Add/edit/delete dialogs modify this local list;
they do not fetch a row again from the server. Save sends the current complete
route plan, including deletion intent, to the route-plan endpoint.

This deliberate local-first model makes driving/planning interaction fluid and
lets the organizer decide when to persist. The server validates ownership,
canonical order, item subtype, and lifecycle before replacing the saved plan.

### Capturing route items

Adding an item opens an NRI/Checkpoint choice dialog.

- An NRI uses live distance and optional location/heading, then opens an edit
  dialog for instruction text, notes, type, speed policy, pause, and transit
  duration.
- A checkpoint obtains a stabilized precise location before opening its details
  dialog with editable type, name, notes, distance, latitude, longitude, and
  heading.
- The first planning operation must establish a GPS-only START checkpoint if
  none exists. It is the only START allowed.

`PreciseLocationService` captures sufficiently stable coordinates. The
PrecisionDrive calibration gate is deferred until START is recorded so the
organizer can establish a start location before mounting in the car.

### Zone and transit rules

Zone availability is derived from saved/local NRI order. Only the matching end
type is available when a free zone/transit is open; checkpoints are disabled
until it closes. Begin Transit records a monotonic start. End Transit offers:

```text
ceil((elapsedMillis × 1.20) / 60,000) × 60,000
```

as a suggested duration, which remains editable. Publish validation rejects an
open zone/transit.

## Odometer and PrecisionDrive

Planning embeds the reusable `rally_lib` odometer controls. It displays
mileage, supports direct entry/reset/forward/park/reverse/bump functions, and
uses shared park/reverse sounds and mode indication.

The calibration widget is mount-based. It asks the organizer to mount the
phone, continue, then drive forward as needed for sensor calibration. It can
be manually requested from settings. PrecisionDrive is used to improve
location continuity while planning, but a normal GPS START capture is allowed
before calibration.

## Timing-plan design

Timing-plan calculation is a server operation triggered from Route Actions.
The server processes ordered route items and creates/replaces a
`RouteTimingPlan` with `RouteTimingPoint` records. It uses speed policy,
pauses, transit durations, restarts, route defaults, and car-zero start.

The app receives and displays the calculated plan only; it does not duplicate
authoritative timing arithmetic. Editing a route field that affects timing
invalidates the prior plan on the server. Publication requires a current valid
plan and route validation such as START/FINISH presence.

`RALLY_SPEED` resolves from the route's configured default speed during timing
calculation; `CUSTOM` uses the NRI-specific speed; `INHERIT` preserves the
preceding applicable speed. This makes route copies at alternate rally speeds
possible without rewriting every NRI.

## Publishing and competitor packages

Route publish calls an authenticated route endpoint. When a rally has no event
password, Route Actions prompts once and passes it securely; the server stores
the password configuration at rally scope. Later route publishes reuse the
existing configuration.

Server validation transitions `PLAN` to `ACTIVE` only when the route is ready.
After this point it supplies a versioned immutable competitor package through
the compete API. Organizer planning/test-drive actions are disabled locally as
a defense-in-depth UI rule; the server remains authoritative.

## Event operations and scoring

### Competitors and telemetry

`CompetitorsScreen` loads route registrations. Organizers can manage allowed
competitor records and open `CompetitorTelemetryScreen`. The telemetry view
renders checkpoint acquisition geometry, colored checkpoint types, recorded
trajectory samples, and calculated intercepts. Table/map selection remains
synchronized.

### Live scoreboard

`CompetitionScoreboardScreen` calls the organizer scoreboard API. It renders
cars as rows, timed controls as `CP n` columns, and points or `-` when absent.
The view periodically refreshes and distinguishes preliminary from final
results.

### Review and finalization

`CompetitionResultsScreen` is the organizer scoring workspace. Its top
component is a full-width checkpoint scoreboard; its bottom component shows
one selected car's detailed results. Tapping a car/checkpoint selects the
appropriate row and scroll target. Green indicates a matching accepted result;
yellow indicates a result requiring attention.

Actions call server resolution operations:

- accept server calculation;
- accept competitor calculation;
- accept backup-device evidence;
- set a manual points/result override with a reason;
- drop the checkpoint for all competitors with a reason; or
- clear a resolution before finalization.

The app does not invent official scores. It displays server-calculated values
and sends an organizer's documented decision. The server validates finalization
and refuses unresolved required work before setting the route complete/final.

## Security and operational constraints

- Bearer access token and tenant header are applied to every organizer API
  call.
- Providers and temporary HTTP clients are disposed after use.
- Destructive actions require confirmation in UI and authorization server-side.
- Active/completed route mutation is rejected by both UI state and API policy.
- Credential/session interruption presents recovery actions rather than
  exposing organization data without authentication.

## Testing priorities

- Provider requests include bearer authorization and organization ID.
- Route local edits correctly renumber and save subtype data/deletions.
- Planning map/table synchronization and selection behavior.
- Route-state guards for editing, publishing, and deletion.
- Timing plan rendering of speed policy, pause, car-zero time, and invalidated
plans.
- Scoring resolution actions and permissions.
- PrecisionDrive calibration behavior with GPS-only START capture.

## Future architecture work

Track mode will add live location ingestion and a map of all competitor teams.
It should remain a separate operational screen backed by server-authorized
location summaries rather than coupling live tracking to the planning map.
