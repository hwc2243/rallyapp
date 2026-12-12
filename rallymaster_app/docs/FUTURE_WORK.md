# RallyMaster App Future Work

This list tracks RallyMaster capabilities intentionally deferred from the
current route-planning workflow.

## Track mode

- [ ] Add a RallyMaster-only **Track mode** for monitoring a live rally.
- [ ] Show a map with the latest reported location of every registered
  competitor team on the selected rally route.
- [ ] Clearly identify each competitor by car number and provide a useful
  freshness indicator for the last received location.
- [ ] Allow the official to select a competitor from the map or a companion
  list and open an individual competitor view.
- [ ] In the individual competitor view, show the competitor's current or last
  known location, completed checkpoints, per-checkpoint score, and running
  total score.
- [ ] Define the supporting server APIs and data model for periodic primary
  device location reports, checkpoint-completion results, and score summaries.
- [ ] Restrict live tracking data to authorized RallyMaster users in the
  rally's organization and retain it only according to the event privacy and
  audit policy.

## Push notifications

- [ ] Add Firebase Cloud Messaging (FCM) push notifications for organizer SOS
  alerts after the Apple Developer Program certificate and APNs credentials are
  available.
- [ ] Register iOS and Android organizer-device notification tokens with the
  server, scoped to the selected organization and rally, with a recent-active
  heartbeat and token-refresh handling.
- [ ] Target SOS notifications only to active organizer devices assigned to
  the affected rally; include incident, route, and location data so a tap
  opens Live View at the SOS point.
- [ ] Configure iOS Push Notifications and Remote Notifications capabilities,
  upload the APNs authentication key to Firebase, and keep Firebase sender
  credentials outside source control.

## Route documents and exports

- [ ] Generate a competitor-facing printable route-instruction document that
  includes NRIs and omits checkpoints and other organizer-only controls.
- [ ] Support a useful export format such as PDF and/or CSV, with a clear
  route/rally title, date, and version or generation timestamp.
- [ ] Add final-results export and per-car scorecards for RallyMaster review,
  competitor distribution, and event records.

## Test Drive mode

- [ ] Replace the current Test Drive placeholder with a non-official route
  execution mode for `PLAN` routes.
- [ ] Validate GPS/PrecisionDrive calibration, route progression, checkpoint
  detection, and timing-plan behavior without creating official competitor
  scores, registrations, or results.
- [ ] Clearly mark Test Drive data as non-official and provide a way to reset
  a test run before planning resumes.

## Backup-device operations

- [ ] Extend organizer review tools for comparing primary and backup checkpoint
  evidence side-by-side, including applied time allowances.
- [ ] Define and implement the operator workflow for selecting backup evidence
  as the official result, recording its reason, and exposing the decision in
  the audit history.
- [ ] Evaluate a future backup-device replacement/promotion policy separately;
  it must not silently replace the primary device's official authority.

## Operational history and resilience

- [ ] Add a dedicated SOS and route-alert history view, including recipients,
  delivery/acknowledgement timestamps, cancellations, resolutions, and export.
- [ ] Add visible operational queue status and recovery tools for pending score
  submissions, telemetry uploads, SOS requests, alert acknowledgements, and
  other offline work.
- [ ] Run end-to-end field tests covering loss/restoration of connectivity,
  app restart/crash recovery, alert/SOS lifecycle, scoring submission retry,
  and production database upgrades.
