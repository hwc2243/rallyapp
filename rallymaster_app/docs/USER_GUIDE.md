# RallyMaster User Guide

Welcome to **RallyMaster**, the organizer app for designing, timing, running, and scoring Time-Speed-Distance (TSD) road rallies.

---

## 1. Overview & Getting Started

### What RallyMaster Does
RallyMaster guides you through the complete lifecycle of a TSD rally from a single mobile app:

1. **Event & Route Setup:** Organize your rallies, set club-wide distance and scoring units, and configure route start times and speeds.
2. **In-Car Route Survey (Recce):** Drive the proposed course with a live map and rally odometer to record **NRIs (Next Rally Instructions)** and **Checkpoints** with stabilized GPS coordinates.
3. **Timing Plan & Publishing:** Automatically generate a car-zero timing plan and publish an immutable route package for competitors using the **RallyMaster Compete** app.
4. **Live Operations & Scoring:** Monitor live provisional standings, inspect competitor GPS telemetry at controls, resolve timing exceptions or backup-device evidence, and finalize official results.

### Required Permissions & Device Preparation
Before heading out for a route survey or running an event, confirm the following on your phone or tablet:

* **Location Services (GPS):** Allow precise location access (**While Using the App**). RallyMaster needs GPS to display your position on the map, capture the route **Start** checkpoint, drive the odometer, and stabilize checkpoint coordinates.
* **Biometrics (Face ID / Device Unlock):** RallyMaster protects your organizer session automatically. If you switch away from the app for more than 1 minute, the screen locks and displays **RallyMaster is locked**. Tap **Unlock with Face ID** (or your device biometric prompt) to resume.
* **Screen Wake Lock:** While the **Plan** screen is open, RallyMaster keeps your display awake automatically so you do not have to tap the screen while driving.
* **Vehicle Mount:** Use a sturdy dashboard or windshield mount when surveying a route so **PrecisionDrive Assist** can calibrate accurately to your vehicle.

### Signing In & Selecting Your Organization
1. Open **RallyMaster** and tap **Sign in** to authenticate with your organizer account. *(On subsequent launches, you will unlock with biometrics first.)*
2. On **Select organization**, tap your rally club or organizing group. *(If your account belongs to only one organization, RallyMaster selects it automatically.)*

![Sign In and Organization Selection](images/sign_in_and_select_org.png)

### Creating a Rally Event & Setting Event-Wide Defaults
After selecting your organization, you arrive at **Select rally**.

![Select Rally Screen](images/select_rally.png)

* **To open an existing rally:** Tap its card.
* **To inspect, edit, or delete a rally:** Use the **View rally** (eye), **Edit rally** (pencil), or **Delete rally** (trash) buttons on the card.
* **To create a new rally:** Tap the **+** (**Add rally**) button in the top-right corner and complete the **New rally** form:

![New Rally Configuration Screen](images/create_rally.png)

1. Enter the **Rally name** (required), optional **Description**, and tap **Choose date** to set the **Rally date**.
2. Under **Rally defaults**, configure the event-wide rules and starting values for new routes:
   * **Distance unit:** Choose **Miles** or **Kilometers**. This applies to every route, distance, and speed in the rally.
   * **Scoring unit:** Choose **Seconds** or **Hundredths of a minute (cents)**. This applies to all scoring across the rally.
   * **Car start interval:** Enter the gap between starting cars in `mm:ss` format (default `1:00`). This applies to every route in the rally.
   * **Default rally speed** *(Optional)*: Starting CAST speed for new routes.
   * **Default restart interval** *(Optional, `mm:ss`)*: Starting pause after a restart checkpoint before car zero begins the next leg on a whole minute.
   * **Default pause** *(Optional, `mm:ss`)*: Starting pause duration prefilled when adding NRIs (for example, at stop signs).
3. Tap **Create rally** (or **Save changes** when editing).

> **Note:** Once any route in a rally is published (`ACTIVE`), rally-wide details can no longer be edited. Changing rally defaults later does not overwrite values already saved on existing routes.

---

## 2. Planning & Building a Rally (Route Survey / Recce)

### Creating, Copying & Managing Routes
Inside a rally, **Select route** lists all routes along with their current status badge:

* **`PLAN`**: Editable route currently being built or surveyed.
* **`ACTIVE`**: Published route live for competitors; planning edits are locked.
* **`COMPLETED`**: Finalized event; scoring is locked.

![Select Route Screen](images/select_route.png)

* **Create a new route:** Tap **+** (**Add route**) in the top-right corner.
* **Copy an existing route (ideal for multi-speed classes):** Tap the **Copy route** (duplicate) icon on any route card. RallyMaster clones all existing NRIs and checkpoints into a new `PLAN` route so you can assign a different **Default speed** or **Car-zero start** without re-driving the course.
* **View, Edit, or Delete:** Use the **View route** (eye), **Edit route** (pencil), or **Delete route** (trash) icons on a card. *(Only `PLAN` routes can be edited or deleted.)*

On **New route** (or **Edit route** / **Copy route**):

![New Route Form](images/create_route.png)

1. Enter **Route name** (required) and optional **Description**.
2. Confirm **Time zone** (defaults to `America/New_York`).
3. Set **Car-zero start** by tapping the date and time buttons (using the **Select car-zero start time** picker).
4. Set **Maximum checkpoint score** (defaults to `100`).
5. Review or override **Default speed**, **Restart interval** (`mm:ss`), and **Default pause** (`mm:ss`), which are prefilled from your rally defaults.
6. Tap **Create route** (or **Save route** / **Copy route**).

### Route Map & Planning Tools
When you tap a route card, **Route actions** opens. For a `PLAN` route, tap **Plan** to enter the route survey workspace.

![Route Actions Screen for a Planning Route](images/route_actions_plan.png)

> **About Map & KML Tools:** RallyMaster displays an interactive street map with numbered pins for every instruction (**`NRI n`**) and checkpoint (**`CP n`**), and lets you edit coordinates and mileages directly on any item. Importing external KML or GPX files is not currently built into the app—routes are built by driving the course with live GPS and odometer tracking, entering coordinates manually in item dialogs, or cloning an existing route with **Copy route**.

On the **Plan** screen:
* **Split-Screen Map & Table:** Drag the divider bar between the map and the route table to resize either pane in portrait or landscape.
* **Map Controls:**
  * **Follow:** Keeps the map centered on your live blue location dot. Panning the map manually pauses follow mode until you tap **Follow** again.
  * **Zoom in** (`+`) / **Zoom out** (`-`): Adjusts map zoom.
  * **Orient north up** (compass rose): Resets map rotation back to north-up.
* **Synchronized Selection:** Tap any **NRI n** or **CP n** marker on the map to highlight and scroll to that row in the table; tap any row in the table to center the map on that item.

### Driving the Proposed Route (Recce)

#### Step 1: Capture the Route Start
If your route does not yet have a `START` checkpoint when you tap **Plan**, RallyMaster prompts **Set route start**:

![Set Route Start Prompt](images/recce_capture_start.png)

1. Pull safely up to your exact route starting point.
2. Tap **Capture start**. RallyMaster acquires a GPS fix (requiring accuracy of 50 meters or better) and saves **CP 1** (**Start**) at mileage `0.000`.
3. *(Only one `START` checkpoint is permitted per route.)*

#### Step 2: Calibrate PrecisionDrive Assist
Immediately after `START` is captured (unless a calibration for your current vehicle mount is already saved), the **Calibrating PrecisionDrive Assist** screen appears:

![Calibrating PrecisionDrive Assist Overlay](images/precision_drive_calibration.png)

1. Mount your phone securely in its normal driving position and tap **Continue**.
2. Keep the vehicle completely still for a few seconds while RallyMaster learns the phone's orientation.
3. Drive forward in a straight line until the screen closes automatically (once both a GPS course and compass heading are locked in).
4. *(If your device does not have a compass sensor, tap **Use GPS-only calibration** to continue with GPS-assisted positioning.)*

#### Step 3: Using the Live Plan Screen & Odometer
Once calibrated, you are ready to drive the course and log route items.

![Plan Screen Split View](images/plan_screen_split.png)

To view or adjust your survey mileage at any time, tap the **MILEAGE** readout at the bottom-left to open **RALLY ODOMETER**:

![Rally Odometer Dialog](images/rally_odometer_dialog.png)

* **TOTAL MILEAGE — TAP TO ENTER:** Tap the green digital display to type an exact distance (**SET TOTAL**).
* **RESET:** Zeroes the odometer.
* **Forward / Park / Reverse:** Match your vehicle's movement so backing up or sitting parked does not add forward distance. *(RallyMaster plays an audio reminder while **Park** or **Reverse** is active.)*
* **BUMP − / BUMP +:** Adjusts mileage up or down by your configured **Bump Amount**. *(Shows an **`x2`** badge when **Require Double-Tap for Bumps** is enabled in **Settings**.)*

#### Step 4: Dropping NRIs (Next Rally Instructions)
1. At the turn, sign, or mileage point where you want an instruction, tap **+** (**Add route item**).
2. In **Add route item**, tap **NRI**.

![Add Route Item Choice Dialog](images/recce_add_item_choice.png)

3. Fill in **Route instruction details**:
   * **Instructions:** Clear navigation wording for competitors (e.g., *"Right at stop sign onto Mill Rd"*).
   * **Notes:** Optional rallymaster notes.
   * **NRI type:**
     * **Standard:** Normal route instruction.
     * **Begin Free Zone** / **End Free Zone:** Marks an untimed free zone.
     * **Begin Transit** / **End Transit:** Marks a transit zone between timed sections.
     * *Zone rules:* You cannot open a new Free Zone or Transit while one is already active. While inside a Free Zone or Transit, only **Standard** and the matching **End** type are available, and **Checkpoint** creation is disabled.
   * **Speed for next leg:** Prefilled with the most recent speed (or the route's **Default speed**). Enter a custom CAST speed, leave blank to inherit the previous leg's speed, or tap **Rally Speed** (when a route default speed is set) to bind the leg to the route's **Rally Speed** (`RS`).
   * **Pause (`mm:ss`):** Optional pause applied at this NRI (adds delay to all items after this point without changing arrival at the NRI itself). If the route has a **Default pause**, use the **−** (**Subtract default pause**) and **+** (**Add default pause**) buttons to step by that increment.
   * **Transit duration (`mm:ss`):** Appears when **NRI type** is **End Transit**; enter the allowed transit duration in `mm:ss`.
   * **Mileage (mi)**, **Latitude**, **Longitude**, **Heading (degrees):** Pre-filled from your odometer and GPS; adjust if needed.
4. Tap **Add instruction**.

![Route Instruction Details Dialog](images/recce_nri_details.png)

#### Step 5: Placing Checkpoints / Controls
1. Stop safely at the exact control location (ensure no Free Zone or Transit is currently open).
2. Tap **+** (**Add route item**), then tap **Checkpoint**.
3. Wait while **Obtaining precise location** stabilizes the fix (RallyMaster waits up to 60 seconds for 3 tight GPS readings within 10 m accuracy and 8 m spread).
4. In **Checkpoint details**, configure:
   * **Checkpoint type:**
     * **Timed Control:** Scored checkpoint on the rally route.
     * **Time Check:** Informational time check (not scored as a timed control).
     * **Restart:** Segment restart control; car zero applies the route's **Restart interval** and restarts on a whole minute.
     * **Finish:** Final control of the route (required to calculate a timing plan and publish).
     * **Offcourse Control:** Off-course control/trap.
   * **Name** & **Notes** *(Optional)*: Control name or marshaling notes.
   * **Latitude**, **Longitude**, **Heading (degrees)**, **Distance (mi)**: Pre-filled from the stabilized fix and odometer; editable if needed.
5. Tap **Add checkpoint**.

![Checkpoint Details Dialog](images/recce_checkpoint_details.png)

### Editing, Saving & Finalizing the Plan
All additions, edits, and deletions are held locally on your device until you save, keeping in-car work fast and reliable.

1. **Filter the table:** Use **All**, **NRIs**, or **CHKPTs** above the table to focus on specific items.
2. **Edit or delete items:** Tap the **`⋮`** (**Route item actions**) menu on any row and choose **Edit** or **Delete**. Deleting an item automatically renumbers all canonical positions, `NRI` numbers, and `CP` numbers.
3. **Save your work:** Tap **Save** in the top-right bar. Wait for the **`Route saved`** confirmation before exiting. *(If you tap the back arrow with unsaved edits, **Discard unsaved changes?** will prompt you to **Keep planning** or **Discard**.)*

### Calculating & Viewing the Timing Plan
Once your survey is saved with both a `START` and `FINISH` checkpoint (and no open Free Zone or Transit):

1. Return to **Route actions** and tap **Calculate timing plan**.
2. RallyMaster computes the official car-zero schedule from your ordered NRIs, CAST speeds (`RALLY_SPEED`, custom, or inherited), pauses, transit durations, restarts, and **Car-zero start** time, then confirms `Timing plan calculated (version n).`.
3. Tap **View timing plan** to open **Route timing plan** and inspect every **ITEM**, **DISTANCE**, car-zero **ARRIVAL**, **SPEED**, **PAUSE**, and **DESCRIPTION**.

![Route Timing Plan Table](images/route_timing_plan.png)

> **Important:** Any edit to route items or timing settings invalidates the previous timing plan. Always run **Calculate timing plan** again after editing a route.

---

## 3. Running the Event

### Pre-Event Check & Publishing the Route
> **Note on Test Drive:** On **Route actions**, a **Test Drive** button appears for `PLAN` routes. This feature is currently a placeholder (`Not yet implemented.`) and is not required to publish or run your event.

When your timing plan is finalized and verified:

1. Open **Route actions** for your `PLAN` route and tap **Publish**.
2. **First route in the rally:** **Publish route** prompts you to create the shared **Event password**. Competitors will enter this password in **RallyMaster Compete** to register for any route in this rally. Tap **Publish**. *(Later routes in the same rally reuse this password automatically without prompting again.)*
3. Once published, RallyMaster confirms **`Route published and ready for competitors.`**:
   * The route status becomes **`ACTIVE`** and the button changes to **Published**.
   * **Plan**, **Test Drive**, and **Calculate timing plan** are locked so the route package downloaded by competitors cannot change mid-event.
   * Live operational tools appear: **Live scoreboard**, **Review results**, and **Competitors**.

![Publish Route Event Password Prompt](images/route_publish_password.png)

![Route Actions Screen for an Active Route](images/route_actions_active.png)

### Managing the Official Clock & Compete App Data Flow
* **Official Clock & Car Offsets:** All checkpoint target times are anchored to the route's **Car-zero start**, **Time zone**, and the rally's **Car start interval**. Each car's ideal arrival and restart times are automatically offset by its car number.
* **How Data Flows from Compete:**
  1. Competitors enter the shared **Event password** in **RallyMaster Compete** to download the immutable route package and register their car number, driver, and navigator.
  2. As cars pass each control, **RallyMaster Compete** records their arrival timestamp and GPS trajectory samples and uploads them to RallyMaster.
  3. RallyMaster automatically scores each timed control against the timing plan and surfaces updates in real time.

### Monitoring Active Legs, Competitors & Controls
During the rally, use the three live screens on **Route actions**:

1. **Live scoreboard:**
   * Auto-refreshes every **10 seconds** (or tap the refresh icon anytime).
   * Displays **CAR**, each timed control (`CP n`), and **TOTAL** points (`-` appears for controls not yet reached).
   * Shows **`Preliminary results — subject to RallyMaster review.`** while the event is underway.

![Live Scoreboard Screen](images/live_scoreboard.png)

2. **Competitors:**
   * Lists every registered team (**CAR**, **DRIVER**, **NAVIGATOR**). Pull down to refresh.
   * Tap the **map icon** (**View telemetry** / **View checkpoints and telemetry**) on any team row to open **Telemetry · Car n**.
   * Inside **Telemetry · Car n**, you see color-coded checkpoint pins (`START` green, `FINISH` red, `TIMED_CONTROL` blue, `OFFCOURSE_CONTROL` amber, `TIME_CHECK` cyan, `RESTART` deep purple), the car's purple GPS path and sample dots, and black-ringed calculated intercept markers. Tap any checkpoint in the list or on the map to inspect upload counts and arrival timestamps.
   * Tap the **trash icon** on a row to remove a duplicate or withdrawn registration (**Delete competitor?**).

![Competitors List Screen](images/competitors_list.png)

![Competitor Telemetry Map and Checkpoint List](images/competitor_telemetry.png)

3. **Review results:**
   * Provides your live organizer scoring console with expected vs. actual arrival times, provisional vs. official totals, and highlighted attention flags for any control needing review.

---

## 4. Scoring & Adjustments

### Automated Scoring
When a competitor's checkpoint timing arrives from **RallyMaster Compete**, RallyMaster matches it against that car's scheduled arrival time from the timing plan and computes penalties in the rally's **Scoring unit** (**Seconds** or **Hundredths of a minute (cents)**), capped by the route's **Maximum checkpoint score**.

Open **Route actions** -> **Review results** to inspect scores:

![Review Results Workspace](images/scoring_review_results.png)

* **Scoreboard Grid (Top / Left):** Shows **CAR** and every `CP n`.
  * **Green cells:** Matched and accepted (`MATCHED`).
  * **Amber cells:** Requires rallymaster attention or awaiting confirmation.
  * Tap any cell to select that car and scroll directly to that checkpoint in the detail panel.
* **Car Detail Panel (Bottom / Right):**
  * Use the **←** and **→** arrows beside the car title to step through cars in numerical order.
  * View the summary line: completed controls, **Official** score, **Provisional** score, and count of controls flagged for review (e.g., `2 review`).
  * Inspect **Checkpoint**, **Type**, **Score**, **Status**, **Expected** time, **Actual** time, and **Actions**.

### Manual Adjustments, Backup Devices & Exceptions
Tap the **`⋮`** menu in the **Actions** column of any checkpoint row in **Review results** to resolve discrepancies:

* **Accept server:** Confirms RallyMaster's automatically calculated arrival time and points for that car at that checkpoint.
* **Use backup evidence:** Applies the timing recorded by a backup timing device while keeping the primary device's checkpoint snapshot for your audit trail.
* **Manual override:** Opens **Manual override** where you can enter exact **Final points**, select the **Result** (**Early**, **Late**, or **On Time**), enter a **Reason**, and tap **Save**.

![Manual Override Modal](images/scoring_manual_override.png)

* **Drop control for everyone:** Opens **Drop control for everyone**, prompts for a **Reason**, and taps **Drop control** to exclude that checkpoint for every competitor on the route (useful if a control was blocked by traffic, roadwork, or an obstruction).
* **Clear resolution:** Appears on any row where you previously applied a decision, letting you revert that decision before finalizing.

#### Handling Missed, Duplicate, or Disputed Controls
1. Open **Competitors** -> tap the **map icon** on the car in question to inspect **Telemetry · Car n**.
2. Verify the car's purple trajectory line and black-ringed intercept point relative to the checkpoint pin and timestamp.
3. Cross-check against any backup clock or marshal log.
4. Return to **Review results** and choose **Accept server**, **Use backup evidence**, **Manual override**, or **Drop control for everyone** with a clear **Reason**.

### Publishing Final Results
You can only finalize once every review-required control across all cars has been resolved (`0 review` remaining).

1. In **Review results**, verify the **Finalize results** (verified checkmark) icon in the top-right bar is active.
2. Tap **Finalize results**.
3. On **Finalize results?** (*"This completes the route and prevents further scoring changes."*), tap **Finalize**.
4. The route status transitions to **`COMPLETED`**, scoring edits are permanently locked, and the **Live scoreboard** banner updates from **`Preliminary results — subject to RallyMaster review.`** to **`Final results`**, making official standings visible to organizers and competitors in-app.

> **Note:** Standings are published directly to the **Live scoreboard** inside RallyMaster and RallyMaster Compete; standalone file export (such as CSV or PDF) is not currently built into the mobile app.

---

## 5. Settings & Event Configuration

All user-facing settings in RallyMaster fall into three areas:

### 1. Rally-Wide Settings (**New rally** / **Edit rally**)
| Setting | Options / Format | Scope | Description |
| --- | --- | --- | --- |
| **Rally name** | Text (required) | Rally | Event title shown to organizers and competitors. |
| **Description** | Text (optional) | Rally | Event summary. |
| **Rally date** | Date picker | Rally | Scheduled date of the event. |
| **Distance unit** | **Miles** or **Kilometers** | Rally-wide | Applies to all routes, distances, and speeds in the rally. |
| **Scoring unit** | **Seconds** or **Hundredths of a minute (cents)** | Rally-wide | Determines how timing errors are scored across all routes. |
| **Car start interval** | `mm:ss` (default `1:00`) | Rally-wide | Time gap between consecutive car numbers on every route. |
| **Default rally speed** | Decimal number (optional) | Default for new routes | Prefills **Default speed** when creating a route. |
| **Default restart interval** | `mm:ss` (optional) | Default for new routes | Prefills **Restart interval** when creating a route. |
| **Default pause** | `mm:ss` (optional) | Default for new routes | Prefills **Default pause** when creating a route. |
| **Event password** | Password (set on first **Publish**) | Rally-wide | Shared password competitors use to register for routes in this rally. |

### 2. Route-Level Settings (**New route** / **Edit route**)
| Setting | Options / Format | Description |
| --- | --- | --- |
| **Route name** | Text (required) | Name of the route or leg. |
| **Description** | Text (optional) | Route summary. |
| **Time zone** | Time zone ID (default `America/New_York`) | Official time zone used for car-zero and control times. |
| **Car-zero start** | Date & time picker | Exact departure date and time for Car 0. |
| **Maximum checkpoint score** | Whole number (default `100`) | Maximum penalty points awarded at any single timed control. |
| **Default speed** | Decimal number (optional) | Route-level **Rally Speed** used by NRIs set to **Rally Speed**. |
| **Restart interval** | `mm:ss` (optional) | Pause added after a **Restart** control before resuming on a whole minute. |
| **Default pause** | `mm:ss` (optional) | Default pause step used by the **+** / **−** buttons in **Route instruction details**. |

### 3. App & Planning Preferences (**Settings** from the gear menu on **Plan**)
Open the gear icon in the top-right corner of the **Plan** screen and tap **Settings** (or **About** to view app version, support contact, privacy policy, and open-source licenses).

![Settings Screen](images/settings_screen.png)

| Section | Setting | Options / Range | Description |
| --- | --- | --- | --- |
| **Calibration Factor** | **Calibration Factor** | 5 decimal places (min `0.00001`) | Multiplies measured distance so your planning odometer matches official route mileage. |
| **Bump Increment** | **Bump Amount (MI)** / **(KM)** | 3 decimal places (min `0.00001`) | Distance added or subtracted by **BUMP +** and **BUMP −** in **RALLY ODOMETER**. |
| **Bump Increment** | **Require Double-Tap for Bumps** | On / Off | When on, **BUMP −** and **BUMP +** require a double-tap (marked with **`x2`**) to prevent accidental taps while driving. |
| **Display Settings** | **Use Metric (KM)** | On / Off | Switches odometer and bump displays between **Kilometers** and **Miles**. |
| **PrecisionDrive Assist** | **Enabled during planning** | Status indicator | Confirms sensor-fusion continuity is active during route planning. |
| **PrecisionDrive Assist** | **Engage when GPS accuracy exceeds (m)** | `1` to `200` meters | GPS accuracy threshold at which PrecisionDrive Assist engages to smooth distance tracking. |
| **PrecisionDrive Assist** | **Recalibrate PrecisionDrive** | Action | Clears the saved mount profile and restarts **Calibrating PrecisionDrive Assist**—use whenever you move the phone to a different vehicle or mount. |

### 4. Security & Competitor Management
* **Automatic Session Lock:** After switching away from RallyMaster for 1 minute, your session is hidden and protected by biometrics (**Unlock with Face ID**).
* **Competitor Management:** On **Competitors**, you can review registered car numbers, drivers, and navigators, inspect per-team telemetry, and remove duplicate or invalid registrations.

---

## 6. Troubleshooting & Field Tips

### Handling GPS Dropouts During Recce
* **Checkpoints time out (`No precise location was available within 60 seconds.`):** Checkpoint capture waits for 3 stable readings within 10 m accuracy. If you are under dense tree cover, next to tall rock faces, or in a canyon, pull slightly forward or into a clearer spot within sight of the control and retry—then fine-tune **Latitude**, **Longitude**, or **Distance** if needed before tapping **Add checkpoint**.
* **Start capture error (`GPS accuracy is ... m`):** Wait 15–30 seconds after exiting a garage or parking structure before tapping **Capture start** so GPS can settle below 50 m accuracy.
* **PrecisionDrive Assist in dead zones:** Keep your phone firmly mounted (not loose in a cupholder or handheld) once calibrated. If GPS accuracy regularly degrades in wooded sections, verify **Engage when GPS accuracy exceeds (m)** in **Settings** is set appropriately for your terrain.
* **Switching vehicles or remounting:** Always tap **Settings** -> **Recalibrate PrecisionDrive** if the phone's angle in the vehicle changes.
* **Overshot a turn or need to back up:** Tap the **MILEAGE** readout to open **RALLY ODOMETER** and select **Reverse** (while backing up) or **Park** (while stopped), or use **BUMP −** / tap **TOTAL MILEAGE** to correct the reading before logging the NRI.
* **Can't add a checkpoint or publish?** Check your route table for an unclosed **Begin Free Zone** or **Begin Transit**. You must add the matching **End Free Zone** or **End Transit** NRI before placing a checkpoint or publishing.

### Reconciling Late-Arriving Competitor Data
* **Missing scores at late controls:** Competitors finishing through low-cell-coverage valleys may upload telemetry minutes after crossing the finish. Pull down to refresh on **Competitors** and tap the refresh icon on **Live scoreboard** and **Review results** before concluding that a team missed a control.
* **Verify before overriding:** Never guess on a disputed or missing checkpoint—open **Competitors** -> **View telemetry** (`Telemetry · Car n`) first to confirm whether the car's GPS track and intercept crossed the control area.

### Best Practices for Backup Timing
* **Run independent backups at key controls:** Keep a synchronized backup clock or marshal timing sheet at Start, Restart, Finish, and critical staffed timed controls.
* **Document every adjustment:** Whenever you use **Use backup evidence**, **Manual override**, or **Drop control for everyone** in **Review results**, enter a clear, concise **Reason** so stewards and competitors have a complete audit trail.
* **Double-check before finalizing:** Once you tap **Finalize results** -> **Finalize**, the route becomes `COMPLETED` and no further scoring edits are allowed. Wait until every car is accounted for and every amber review cell is resolved (`0 review`).
