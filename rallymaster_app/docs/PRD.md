# RallyMaster — Product Requirements

## Product summary

RallyMaster is the organizer application for designing, timing, publishing,
monitoring, and scoring time-speed-distance rallies. It is a Flutter app for
iOS and Android backed by RallyMaster Server. Organizers use it while driving
a planned route to record route instructions and checkpoints, then use the
same application during an event to review competitor results and finalize
scores.

## Goals

- Support a secure organization-scoped workflow from sign-in through scoring.
- Make in-car route planning practical with a live map and odometer.
- Preserve a canonical ordered route containing both NRIs and checkpoints.
- Generate a reproducible car-zero timing plan before publication.
- Safely publish an immutable route package for RallyMaster Compete.
- Give organizers the tools to monitor, review, resolve, and finalize scores.

## Authentication and tenancy

- Authenticate through Keycloak/OIDC.
- Store refresh credentials securely and protect app re-entry with biometrics
  after the configured background grace period.
- On sign-in, load the current user and their organization memberships.
- A user selects an organization before choosing a rally or route. All API
  calls carry the selected organization ID through the tenant discriminator.
- Organizations, rallies, routes, competitors, telemetry, and results are
  visible only within their organization.

## Organizer workflow

```text
Sign in -> select organization -> select or create rally
        -> select, create, or copy route -> route actions
        -> plan / calculate timing plan / publish / operate event
```

The rally and route selection screens show existing records, offer creation,
and use destructive-action confirmation for delete. Routes may be copied to
create a variant for a different rally speed while retaining the route-item
structure.

## Rally configuration

A rally captures shared event settings:

- name, description, and date;
- distance unit: miles or kilometers;
- scoring unit: seconds or hundredths of a minute (cents);
- car-start interval, which applies to every route;
- optional default rally speed, restart interval, and NRI pause; and
- configuration used by publication, including the shared competitor password.

Rally defaults prepopulate a new route but can be overridden at route level
where applicable. Distance/scoring units and car-start interval are rally-wide.
Rally details are no longer editable after any route becomes active.

## Route configuration and lifecycle

Each route belongs to one rally and has a name, description, car-zero start
date/time, time zone, optional default speed/restart interval/pause, maximum
checkpoint score, and lifecycle status:

| Status | Meaning |
| --- | --- |
| `PLAN` | Editable route under construction. |
| `ACTIVE` | Published immutable route available to competitors. |
| `COMPLETED` | Finished competition route; planning and test driving are disabled. |

Route creation defaults from the rally and from the most recent route where
appropriate. Route copy opens the normal create/edit form populated from the
source, then clones its route items. Delete is available only for an
appropriate planning route and deletes dependent planning data safely.

## Route planning

### Plan mode

Plan mode combines:

- a live map with planning markers and map controls;
- the shared RallyMaster odometer UI and PrecisionDrive assistance;
- a route-items table; and
- add, edit, delete, filter, and save controls.

The map initially frames the route's bounding box. Manual map movement disables
automatic location-follow until the organizer explicitly recenters. Selecting
a table item centers the map on its location; selecting a map marker selects
and scrolls to its item. Map labels use `NRI n` and `CP n`.

The app automatically renumbers canonical position, NRI number, and checkpoint
number after additions, edits, and deletions. It retains local plan changes
until Save explicitly synchronizes the plan with the server.

### Start point and PrecisionDrive

Before planning the moving route, the app ensures exactly one `START`
checkpoint exists. START can be captured from ordinary GPS without requiring
in-car calibration. Once START exists, Plan mode begins the PrecisionDrive
mount/calibration workflow for remaining route work. A route cannot add a
second START checkpoint.

### Route instructions

An NRI has sequential `instructionNumber`, optional instruction text and notes,
distance, optional location/heading, instruction type, speed policy, pause,
and transit duration.

Supported types are `STANDARD`, `BEGIN_FREE_ZONE`, `END_FREE_ZONE`,
`BEGIN_TRANSIT`, and `END_TRANSIT`.

- Begin/end selections are constrained by current zone state.
- While a free zone or transit is active, new checkpoints are unavailable.
- Begin Transit starts an elapsed timer. End Transit suggests elapsed time plus
  20%, rounded up to a whole minute; the organizer may edit it.
- NRI pauses apply at that instruction and affect subsequent timing.

An NRI speed can be `INHERIT`, `RALLY_SPEED`, or `CUSTOM`. Rally Speed is
available only when the route defines it. A copied route can therefore use the
same geometry while assigning a different route rally speed.

### Checkpoints

Checkpoint creation captures type, optional name/notes, distance, latitude,
longitude, and heading where relevant. Types are `START`, `TIMED_CONTROL`,
`TIME_CHECK`, `RESTART`, `FINISH`, and `OFFCOURSE_CONTROL`.

The app collects a precise position for normal checkpoint creation and shows a
progress dialog while stabilization is underway. Checkpoints and NRIs use a
single canonical route order but independent displayed number sequences.

## Timing plan

The server calculates a versioned timing plan after the route is saved. It
requires a valid route, including START and FINISH, and evaluates ordered NRIs,
speeds, pauses, transit durations, restarts, and checkpoint distances.

The plan stores car-zero ideal arrival values in milliseconds. The view shows
every route item with distance, car-zero arrival, speed, and pause. A speed
using the route rally speed displays the numeric value followed by
`(Rally Speed)`.

At restart, the plan preserves actual car-zero arrival timing. The competitor
team segment-start display derives its own whole-minute start by adding restart
interval and car offset to the ideal restart arrival.

Changing route timing inputs invalidates/deletes the existing timing plan. A
route must have a valid current timing plan before it can be published.

## Publishing

Publishing changes a `PLAN` route to `ACTIVE` only after readiness validation,
including a valid timing plan and required control structure. The first route
published for a rally prompts for the shared competitor event password; it is
stored server-side and later routes in the rally reuse it without prompting.

An active route becomes the immutable package downloaded by competitor apps.
Planning and Test Drive actions are disabled after activation.

## Event operations and scoring

### Competitors and telemetry

For active routes, organizers can list registered competitors, edit or delete
an appropriate competitor record, and view uploaded telemetry. Telemetry view
plots all controls, acquisition geometry, trajectory points, and calculated
intercepts. It includes a selectable checkpoint list synchronized with the map.

### Live scoreboard

The Live Scoreboard displays cars as rows and timed controls as `CP n` columns.
It periodically refreshes and shows points or `-` for no score. Results are
identified as preliminary until scoring is finalized. Competitors can view the
same summary, without organizer-only details.

### Review results

Review Results presents an organizer-only scoreboard and a selected-car detail
panel. The organizer can navigate cars and checkpoints, compare expected and
actual times, and resolve discrepancies.

- matching results are visually accepted;
- review-required results are highlighted;
- an organizer may accept the server calculation, competitor calculation, or
  backup-device evidence;
- an organizer may assign manual points/outcome with a reason;
- a checkpoint may be dropped for every competitor with a reason; and
- a resolution can be cleared before finalization.

Backup evidence keeps the primary device's checkpoint TA snapshot when used.
Only a RallyMaster can finalize route scoring, and finalization validates that
unresolved review-required/missing required results have been addressed.

## Shared UX

The gear menu includes Settings and About. Settings controls user-facing
planning preferences and supports PrecisionDrive calibration. About shows app
version, ownership/support information, branding, and privacy link.

## Future work

- Track mode showing live competitor locations and individual team progress.
- Organizer message, SOS, and withdrawal workflows.
- More complete route printing and export.
- Advanced offline organizer editing and conflict resolution.
