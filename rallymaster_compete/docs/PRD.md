# RallyMaster Compete — Product Requirements

## Product summary

RallyMaster Compete is the iOS and Android companion used by a competitor team
during a time-speed-distance rally. It downloads an active route package,
records checkpoint crossings, calculates an offline score, and synchronizes
results and evidence with RallyMaster Server. The server remains the official
scoring authority.

Current application version: `0.1.0`. The iOS deployment target is iOS 15.0.

## Goals

- Make discovery, route selection, registration, and restart recovery simple.
- Detect controls reliably in degraded GPS conditions.
- Give prompt checkpoint feedback while retaining reviewable evidence.
- Continue scoring and queue submissions while offline.
- Preserve an in-progress route after an app interruption.

## Roles

| Role | Responsibility |
| --- | --- |
| Primary device | Official team device; submits results and telemetry. |
| Backup device | Paired team device; detects locally but does not submit official results. |
| RallyMaster | Publishes routes, reviews exceptions, and finalizes scoring. |

## Discovery, selection, and registration

### Find my rally

**Find my rally** obtains the device GPS location and calls
`GET /api/compete/events/discover`. It returns rallies when an `ACTIVE` route
has a `START` control within the discovery distance (currently one mile) and
the route is valid for the current date in the rally time zone. No password is
requested until a competitor selects a route.

### Registration

After route selection, the competitor enters the shared event password. The
client calls `POST /api/compete/authenticate` to obtain a short-lived
registration token, then submits driver and navigator names, car number, route
selection, and a stable local device identifier. The server issues a scoped
device credential.

Registrations are route-specific. For a later route/day in the same rally, the
app prepopulates values from the device's most recent registration, while the
competitor may edit them. The server enforces car-number uniqueness for the
route.

The confirmation screen shows rally, route, car number, driver, navigator,
and scheduled rally start before scoring begins. It also provides route back
navigation and backup-device enrollment.

## Resuming and re-registering

The app persists the selected route, route package, registration, crossing
evidence, time allowances, and pending submissions. On launch it offers to
continue an incomplete route or start a new route. A session older than six
days is not resumed automatically. Completed routes can be viewed without
running PrecisionDrive calibration again.

**Reregister** is available to recover a lost device credential or reset local
registration state without silently deleting official server results.

## Downloaded route package

The versioned package contains the rally/route identity, time zone, scoring
unit, car-zero timing-plan points, car-start interval, checkpoint ordering,
location, heading, acquisition radius, intercept tolerance, maximum score,
and segment/restart timing values. A run continues from its downloaded package
without requiring a network request.

## PrecisionDrive and control detection

The app uses shared `rally_lib` PrecisionDrive assistance where supported.
Calibration starts only after `START` is registered because teams commonly
approach START on foot. A device without a magnetometer displays an
acknowledgement and proceeds with GPS-only calibration. The gear menu provides
manual recalibration.

For controls inside the configured acquisition radius, the app records GPS
position, heading, speed, accuracy, and PrecisionDrive estimates.

- `START` and `FINISH` use proximity-oriented handling; they do not require a
  full enter/exit pass or heading match.
- Directional controls require the configured heading cone (currently 120°
  total) and intercept tolerance (currently 40 m).
- Only the first qualifying pass for a checkpoint is used.
- `FINISH` is ignored until at least one checkpoint has registered. It then
  marks the route complete and disables further scoring.

The detector holds points through the computed intercept and uses the first
valid post-intercept point to refine final trajectory time. It provides an
immediate audible crossing acknowledgement near the predicted intercept, then
posts the score only after final timing is available. Baseline, provisional,
and final timing remain visible in the diagnostic screen for field testing.

## Timing and scoring

The server provides car-zero timing-plan values in epoch milliseconds. The
client calculates team expectations as:

```text
team offset = car number × rally car-start interval
expected time = car-zero plan arrival + team offset + segment TA
```

At a restart, the displayed team segment-start time is the ideal restart
arrival plus restart interval plus the team offset, rounded up to the next
whole minute. The server timing plan remains the authoritative timing basis.

For a `TIMED_CONTROL`, the client floors the absolute early/late variance in
the configured unit and applies the maximum checkpoint score when set:

- **seconds**: one point per second;
- **cents**: one point per one-hundredth of a minute.

The app submits the client calculation. The server recalculates it, and a
mismatch is marked for RallyMaster review rather than silently finalized.

### Time allowance

The scoring UI has `30 sec` and `1 min` TA controls with plus/minus actions.
Segment TA affects future controls only and resets at a restart. TA changes
stay local until the next applicable checkpoint is crossed; the exact applied
amount is snapshotted and submitted with that checkpoint. This allows a team
to remove unused TA before reaching the control.

## Checkpoint behavior

| Type | Required behavior |
| --- | --- |
| `START` | Record startup; unlock PrecisionDrive calibration; no score. |
| `TIMED_CONTROL` | Record final intercept time and points. |
| `TIME_CHECK` | Record crossing only. |
| `OFFCOURSE_CONTROL` | Support server-defined off-course segment treatment. |
| `RESTART` | Begin a segment and reset segment TA. |
| `FINISH` | Complete the route, play finish feedback, stop scoring. |

## Offline operation, telemetry, and sync

- Detection and client scoring work from local package data.
- Primary-device checkpoint results enter a durable, idempotent submission
  queue and are retried after failure or by explicit user action.
- The UI shows pending, submitted, synced, and review-required state.
- In-radius samples and calculated intercept evidence are retained for each
  crossing. Telemetry upload is available from the gear menu.
- A later telemetry upload replaces prior telemetry for that competitor/route,
  leaving one current reviewable set on the server.

## Backup devices

The primary can create a one-time pairing QR from confirmation or scoring. A
backup selects **Register as backup device**, scans the QR, and receives the
team/package context needed for local detection. Backup results are not
official submissions. RallyMaster may use backup evidence in a dispute while
retaining the primary device's TA snapshot for that control.

## Competitor experience

The normal scoring screen contains:

- GPS status, rally and route name;
- Rally Time, car number, segment start, segment TA, total score, and rally
  speed when configured;
- TA controls;
- a completed-checkpoint list with Checkpoint, Type, Score, Time, and Status;
- gear actions for About, live scoreboard, telemetry upload, retrying pending
  submissions, recalibration, and re-registration.

The live scoreboard is informational: it shows car numbers and points only,
and never interrupts active scoring. The diagnostic screen is retained for
testing but is not the normal driver-facing interface.

## Privacy, safety, and deferred work

The app requires location access for discovery and scoring. Route, device,
location, and telemetry data are used solely for the selected rally and are
available to its authorized RallyMaster organization. The app is a rally aid,
not a safety system; competitors remain responsible for lawful safe driving.

Deferred: SOS/withdrawal and alert workflows, comprehensive background
tracking, clock-drift policy, competitor-facing final-score detail, and a
fully automated backup-device replacement policy.
