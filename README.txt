GUI Driven Emergency Response Control Centre
Advanced Programming CSE 201 - Assignment 4
(Concurrent Emergency Response Control Centre - extends Assignment 3)
============================================================

1. STUDENT
Name        : Sanchi Gupta
Roll Number : 2025456

2. COMPILE AND RUN
Working directory: the project root (the folder containing "src",
sample_units.csv and sample_incidents.csv). No packages are used.

Compile:
    javac -d out src/*.java

Run:
    java -cp out Main

Main now starts the Swing GUI. The Assignment 2 console menu is still
present as Main.runConsole() (not called in a normal run).
Save/Load use paths relative to the working directory, so start the
program from the project root. Only the standard JDK is needed (no IDE
configuration, no external libraries).

Assignment 4 sections (multithreading) are numbered A4-1 to A4-11 at the
end of this file. Sections 3-9 below are the Assignment 3 text (still valid;
the only model change is the synchronized keywords described in A4-6).

3. MODEL / VIEW / CONTROLLER
Model      : DispatchManager and the unchanged Assignment 2 domain classes
             (ResponseUnit hierarchy, Incident hierarchy, DispatchPolicy,
             exceptions). All dispatch rules stay in the model
             (canHandle, hasResourcesFor, calculateDispatchScore).
View       : Swing components in EmergencyResponseGUI and the custom
             StatusPanel.
Controller : The listeners in EmergencyResponseGUI. Each listener reads the
             form values, validates them, calls one model method and then
             refreshes the display. No dispatch logic is in the GUI.

4. SWING COMPONENTS AND LAYOUTS
JFrame (BorderLayout): NORTH = JTabbedPane with the two forms,
WEST = operations panel (BoxLayout), CENTER = JTextArea in a JScrollPane.
Forms use JPanel with GridLayout; radio buttons use FlowLayout.
Components: JLabel, JTextField, JComboBox, JSlider (1-5), JCheckBox,
JRadioButton + ButtonGroup, JButton, JMenuBar/JMenu/JMenuItem,
JOptionPane (errors and the save/load prefix prompt).
Events: ActionListener (buttons, combo boxes, radio buttons, menu items),
ChangeListener (severity slider). Each listener calls a separate method.

5. CUSTOM AWT DRAWING COMPONENT
StatusPanel extends JPanel and overrides paintComponent(Graphics). Using
Graphics2D it draws three bars (Available Units, Busy Units, Open
Incidents) computed from the DispatchManager each time it paints. It is
repainted by refresh() after every state-changing operation.

6. REUSE OF ASSIGNMENT 2
The GUI holds only a reference to the DispatchManager; it keeps no copy of
the state. The HashMap<String, ResponseUnit> / HashMap<String, Incident>
storage is unchanged. Display uses getAllUnits(), getAllIncidents(),
getAvailableUnits(), getIncidentsByStatus(), generateReport(),
displayDispatchCandidates(), dispatchBestUnit(), resolveIncident(),
saveState() and loadState(). Methods that print (displayInfo,
displayDispatchCandidates) have their System.out text captured and shown in
the text area, so the model classes were not modified.

7. PERSISTENCE FORMAT
Unchanged from Assignment 2: File > Save / Load asks for a prefix and uses
<prefix>_units.csv and <prefix>_incidents.csv (type-coded CSV records).
The provided sample_units.csv / sample_incidents.csv load with prefix
"sample".

8. ASSUMPTIONS
- The text area shows the most recently chosen view; after Dispatch,
  Resolve, Add or Load it is refreshed and the result line is appended.
- Traffic factor is disabled for SEARCH_DRONE (it has none).
- For incident types with a Boolean property the checkbox replaces the
  second numeric field (Fire: hazardous material, Infrastructure: critical
  service, Evacuation: high risk).
- Validation messages for the model's rules come from the existing
  exceptions and are shown in an error dialog and in the text area.

9. TEST SCENARIO
1. File > Load, prefix "sample": units/incidents appear, bars update.
2. Add an Ambulance and a Search Drone (Add Response Unit tab).
3. Report a Medical and a Fire incident (Report Incident tab, use slider).
4. Choose a status radio button and press Show Incidents by Status.
5. Enter an OPEN incident ID, Preview Dispatch, then Dispatch Incident:
   the bar chart changes (Available down, Busy up, Open down).
6. Resolve Incident with the same ID; chart changes back.
7. System Report button.
8. Invalid input: empty unit ID or a non-numeric speed shows an error and
   the program keeps running.
9. File > Save with a new prefix, restart, File > Load with that prefix and
   check the restored data.

============================================================
ASSIGNMENT 4 - MULTITHREADING
============================================================

A4-1. WHAT WAS ADDED
Only one new class (IncidentResponseTask.java), one new button
("Start Response") plus one status label in the Dispatch panel, and
synchronized keywords in DispatchManager. The Assignment 3 model,
polymorphism, collections, reports, StatusPanel and Save/Load are intact.
dispatchBestUnit() still makes the dispatch decision; the thread only
represents what happens AFTER a successful dispatch.

A4-2. CLASS IMPLEMENTING Runnable
IncidentResponseTask (IncidentResponseTask.java). It holds the
DispatchManager, the incident ID, the delay, a message callback and a
"finished" callback. It holds no unit/incident state of its own.

A4-3. WHAT HAPPENS INSIDE run()
1. Posts "Incident <id> is being handled..." to the GUI.
2. Thread.sleep(delay) - the simulated handling period.
3. Calls the existing manager.resolveIncident(id) (the resolve logic is not
   copied; incident -> RESOLVED, unit -> available, assigned ID cleared,
   completed count incremented, resources updated).
4. Requests a GUI refresh with SwingUtilities.invokeLater and then posts
   "Incident <id> resolved." (or an interrupted/failed message).

A4-4. HOW A RESPONSE SIMULATION IS STARTED
The user types an incident ID in the Dispatch field and presses
"Start Response". The listener (startResponse in EmergencyResponseGUI)
checks that the incident exists and is ASSIGNED, creates the Runnable
(new IncidentResponseTask(...)), creates a Thread with it and calls
thread.start(). run() is never called directly, so the work executes in a
new thread and the Swing event-dispatch thread returns immediately. No
sleeping happens in the button listener.

A4-5. SIMULATED DELAY RULE
delay = 2000 ms + 500 ms x incident severity (severity 1-5), i.e. 2.5 to
4.5 seconds. Two responses started within a few seconds overlap.

A4-6. SYNCHRONIZATION - WHERE AND WHY
The DispatchManager (two HashMaps plus the units/incidents inside them) is
shared by the Swing thread and the response threads. The following
DispatchManager methods are synchronized (monitor = the manager object):
- dispatchBestUnit and resolveIncident: each changes several related
  fields (incident status, unit availability, assigned IDs, completed
  count, resources/distance) and must happen atomically, otherwise another
  thread could see e.g. a RESOLVED incident whose unit is still busy, or
  two dispatches could pick the same unit.
- addUnit, addIncident, removeUnit, removeIncident, loadState: change the
  collections / replace them.
- generateReport, getAvailableUnits, getIncidentsByStatus,
  displayDispatchCandidates, saveState: read many fields and must see a
  consistent snapshot while a thread is resolving.
The GUI's refresh() also runs the current view inside
synchronized (manager) so the text area shows a consistent snapshot.
Simple getters and unrelated methods are not synchronized. No locks are
held while sleeping (Thread.sleep is outside any synchronized block), so
one response never blocks another.

A4-7. PREVENTING DUPLICATE SIMULATIONS
The GUI keeps a HashSet<String> of incident IDs with a running simulation
(only touched on the event-dispatch thread). startResponse() does
activeSimulations.add(id); if it returns false a simulation is already
running and an error is shown. The ID is removed (on the event-dispatch
thread) when the thread ends. Incidents that are not ASSIGNED (OPEN or
RESOLVED) are rejected. The manual "Resolve Incident" button is also
refused while that incident has a running simulation.

A4-8. HOW THE BACKGROUND THREAD REFRESHES THE SWING GUI
The thread never touches Swing components. After the model update it calls
SwingUtilities.invokeLater(...) which runs the GUI refresh on the
event-dispatch thread: it re-renders the current text view, repaints the
StatusPanel bars, removes the incident from the "Active responses" label
and appends the final status message. Progress messages are also appended
through invokeLater.

A4-9. InterruptedException
run() catches InterruptedException from Thread.sleep, restores the flag
with Thread.currentThread().interrupt(), does NOT resolve the incident
(it stays ASSIGNED and its unit stays busy, so the model is consistent),
posts "Response simulation for <id> was interrupted; incident remains
ASSIGNED." and still requests a GUI refresh, which also clears the active
marker so the response can be started again. Other RuntimeExceptions from
the model are reported in the same way instead of crashing the program.

A4-10. SAVE / LOAD POLICY WHILE THREADS ARE ACTIVE
- Save is allowed: saveState is synchronized so it writes a consistent
  snapshot; incidents still being handled are saved as ASSIGNED with their
  unit busy (threads are not saved).
- Load is refused while any response simulation is active (an error says
  which incidents), because loading replaces the model and would orphan
  the running threads. Load again after they finish.

A4-11. REPRODUCING THE TWO-CONCURRENT-RESPONSE TEST
1. Compile and run (section 2). 
2. Add Response Unit tab: add U01 (AMBULANCE, speed 100, traffic 1.0) and
   U02 (FIRE_ENGINE, speed 60, traffic 1.0).
3. Report Incident tab: report I01 (MEDICAL, distance 5, severity 3,
   patients 1, critical 0) and I02 (FIRE, distance 5, severity 3,
   area 100, hazardous unchecked).
4. Type I01 in the Dispatch field, press Dispatch Incident; then I02.
   Expected: I01 ASSIGNED to U01, I02 ASSIGNED to U02, both units busy.
5. Type I01, press Start Response. Within 2-3 seconds type I02 and press
   Start Response. The label shows "Active responses: [I01, I02]".
6. While both run, press Show All Units / Show All Incidents / System
   Report: the GUI stays responsive.
7. After about 4-5 seconds both finish: I01 and I02 are RESOLVED, U01 and
   U02 are available, each has Completed Incidents = 1, fuel/water/
   patient resources are updated, the bar chart returns to Busy 0 and the
   text area shows "Incident I01 resolved." / "Incident I02 resolved.".
Extra checks: Start Response on an OPEN or unknown incident -> rejected;
pressing Start Response twice for I01 -> second press rejected; File >
Load while a response is running -> rejected, File > Save works.
