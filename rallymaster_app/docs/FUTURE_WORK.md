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
