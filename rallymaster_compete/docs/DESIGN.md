# RallyMaster Compete — Technical Design

## Scope and boundaries

`rallymaster_compete` is a Flutter application that communicates with the
competitor-facing `/api/compete` API in `rallymaster_server`. It owns
device-local location processing, checkpoint detection, provisional scoring,
durable state, and retry. RallyMaster Server owns route publication,
credentials, package generation, server recalculation, review decisions, and
final results.

The app runs on iOS 15.0+ and Android. It supports an Android external GPS
when Android exposes it as the device/mock location source.

## Runtime architecture

```text
Flutter screens
  ├─ registration / route confirmation
  ├─ scoring screen and diagnostic screen
  ├─ backup pairing and live scoreboard
  └─ calibration and about dialogs

CompetitionSession (durable route context)
  ├─ CompetitionRoutePackage (immutable run input)
  ├─ CheckpointCrossingStore (evidence and crossing state)
  ├─ TimeAllowanceStore (current segment TA)
  ├─ ResultSubmissionQueue (primary durable outbox)
  └─ CompetitionDeviceCredentialStore (secure scoped credential)

Location pipeline
  ├─ Geolocator GPS samples
  ├─ rally_lib PrecisionDrive / GPS-only fallback
  ├─ CheckpointDetectionService
  └─ CheckpointScoringService

CompetitionApiClient
  └─ /api/compete endpoints
```

The source entrypoint is `lib/main.dart`. The primary normal view is
`ScoringScreen`, which reuses the detection engine hosted by
`DownloadedCheckpointsScreen`; the latter also remains the diagnostic view.

## Main modules

| Path | Responsibility |
| --- | --- |
| `models/competition_session.dart` | Minimal durable context required to resume a selected route. |
| `models/competition_route_package.dart` | Decoded immutable route timing/configuration package. |
| `models/competition_checkpoint.dart` | Downloaded checkpoint definition. |
| `models/checkpoint_crossing.dart` | Captured crossing, timing, score, evidence, and sync state. |
| `services/competition_api_client.dart` | Typed HTTP access to competitor endpoints. |
| `services/checkpoint_detection_service.dart` | Candidate selection, geometry, heading, and crossing lifecycle. |
| `services/checkpoint_scoring_service.dart` | Timing-plan based local expected-time and score calculation. |
| `services/checkpoint_crossing_store.dart` | Durable per-run crossings and telemetry evidence. |
| `services/result_submission_queue.dart` | Idempotent primary-device result outbox and retry. |
| `services/time_allowance_store.dart` | Local current-segment TA until it is snapshotted at a control. |
| `services/competition_session_store.dart` | Launch/resume/new-route lifecycle. |
| `services/competition_device_credential_store.dart` | Secure storage for server-issued credentials. |
| `widgets/precision_drive_calibration_gate.dart` | Magnetometer check, mount/calibration instruction, and fallback. |

## Session lifecycle

```text
launch
  ├─ no valid session ──────────────> Find my rally
  └─ saved session younger than 6d ─> Continue / Start new route / Reregister
                                      │
                                      └─ active session
                                           ├─ register START
                                           ├─ PrecisionDrive calibration
                                           ├─ detect/score controls
                                           └─ FINISH -> completed session
```

`CompetitionSession` intentionally contains only resumable route context.
Crossings, TA, telemetry, and submissions are separate stores keyed by the
run ID. This prevents a new route from inheriting prior-route timing data.

## Authentication and registration

1. Discovery requests nearby events without a password.
2. The app lists active routes for the chosen rally.
3. Password authentication returns a short-lived registration token.
4. Registration returns the team entry and a scoped device credential.
5. The credential is stored in secure storage and sent as a bearer token for
   route package, checkpoint submission, telemetry, scoreboard, and pairing
   operations.

Server recovery endpoints permit an existing device registration to obtain a
replacement credential. This is distinct from the event password and does not
change recorded results.

## Route package and timing

The package is the immutable client contract for an active run. It must carry
all values required to score with no network connection:

- rally/route IDs, names, time zone, status, and package/plan version;
- car-zero start and per-item timing-plan arrivals;
- car-start interval, scoring unit, and maximum-score policy;
- acquisition radius and control geometry; and
- ordered checkpoint types and segment/restart values.

The app derives team timing from server-plan timestamps. It never recalculates
planner route durations locally. For a timed checkpoint:

```text
car offset       = car number × car-start interval
team ideal time  = plan car-zero arrival + car offset + segment TA
variance         = actual final intercept - team ideal time
points           = floor(abs(variance in scoring unit)), capped if needed
```

At restart, the display computes a team segment start from ideal restart
arrival + restart interval + car offset, rounded up to the next whole minute.
The next checkpoint continues to use its timing-plan arrival value.

## Location and detection pipeline

```text
GPS sample
  -> normalize timestamp, accuracy, speed, heading
  -> feed PrecisionDrive if calibrated/supported
  -> consider eligible unfinished checkpoints
  -> capture in-radius evidence for candidates
  -> calculate baseline / trajectory intercept estimate
  -> validate heading cone and intercept tolerance
  -> capture first valid post-intercept point
  -> final trajectory refinement
  -> persist crossing and calculate local score
  -> queue official submission on primary device
```

START and FINISH bypass the normal enter/exit directional requirement. START
requires reliable proximity evidence and unlocks the calibration gate. FINISH
is eligible only after at least one checkpoint is registered. Timed controls
use geometry and heading validation; the first qualifying crossing wins.

`PrecisionDriveCalibrationGate` first tests magnetometer availability. A
missing magnetometer does not block competition: the user acknowledges the
limitation, and the detector proceeds with GPS-only calibration behavior.

## Evidence model

For each crossing, retain the samples used within the acquisition area plus
the calculated intercept values: latitude, longitude, heading, speed,
accuracy, distance, timestamp, and baseline/provisional/final times. This
evidence supports telemetry map review and server-side investigation.

Telemetry upload is explicit. The server keeps one telemetry set per
competitor/route; a subsequent upload replaces the prior set. This avoids
multiple conflicting traces while still allowing a corrected upload.

## Offline submission and TA snapshotting

`ResultSubmissionQueue` is a durable outbox. It serializes a stable submission
ID with each primary-device crossing, attempts upload immediately, and retries
later. Server endpoints must treat a repeated submission ID as the same event.

The TA UI changes only the local current-segment value. At the next applicable
checkpoint, the crossing stores the applied TA and sends it in the result
payload. The server persists a `CompetitorTimeAllowanceSnapshot` alongside the
checkpoint result. Therefore a competitor can add or remove TA until the next
control but cannot retroactively change the submitted snapshot.

Backup-device crossings use the same detector and local store, but do not
enter the official outbox. Their data is available as backup evidence to
RallyMaster review.

## Server interaction groups

| Group | Examples |
| --- | --- |
| Discovery | discover nearby rallies; list active routes. |
| Registration | authenticate password; create/restore registration; get latest registration; re-register. |
| Package | download route package and checkpoints. |
| Competition | submit checkpoints, obtain scoreboard, upload telemetry, retry pending results. |
| Devices | create/redeem/remove backup pairing. |

The client translates non-success HTTP responses to `CompetitionApiException`.
Screens should surface a user-safe message while retaining status/body detail
in debug diagnostics where useful.

## UI design

The scoring UI prioritizes glanceability:

1. GPS status and rally/route identity.
2. Rally Time, car number, segment start, segment TA, score, and optional
   rally speed.
3. Large, vertically centered TA increment/decrement controls.
4. A scrolling completed-checkpoint table with checkpoint, type, score, time,
   and submission status.

The live scoreboard is a separate read-only screen and must never pause
location capture or scoring. The gear menu owns non-driving actions: About,
manual recalibration, telemetry upload, retry, live scoreboard, and
re-registration.

## Security and privacy

- Event quick links and rally IDs are identifiers, not credentials.
- Event passwords are submitted only for authentication and are never stored
  as long-lived client secrets.
- Scoped device credentials reside in secure storage.
- All production API traffic uses HTTPS.
- Server authorization restricts organizer results and telemetry to the
  owning organization.

## Testing priorities

- Pure geometry tests using recorded traces for heading, radius, and intercept
  behavior.
- Score tests for seconds/cents, floor rounding, maximum score, TA, and
  restart transitions.
- Persistence tests for launch/resume/new-route and six-day expiry.
- Outbox/idempotency tests across offline, retry, and duplicate submission.
- Device-role tests proving backup cannot submit official results.
- Physical tests using ordinary phone GPS and external Android mock GPS,
  including no-magnetometer GPS-only calibration.

## Known deferred design areas

- SOS, withdrawal, and organizer message delivery/acknowledgement.
- Long-lived background location execution and battery policy.
- Clock drift detection against event time.
- Full backup-device promotion/replacement policy.
- Competitor-facing detailed final-score explanation.
