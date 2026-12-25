import java.util.function.Consumer;

import javax.swing.SwingUtilities;

/**
 * The background work done while a response unit handles an incident that
 * has already been dispatched (state ASSIGNED).
 *
 * The task does not select the unit and does not contain any resolution
 * logic: it only waits for a simulated handling period and then asks the
 * existing DispatchManager to resolve the incident.
 *
 * It never touches Swing components itself. Messages and the final GUI
 * refresh are handed to the event-dispatch thread with
 * SwingUtilities.invokeLater().
 */
public class IncidentResponseTask implements Runnable {

    private final DispatchManager manager;
    private final String incidentId;
    private final long durationMillis;
    private final Consumer<String> messageSink;   // runs on the EDT
    private final Runnable onFinished;            // runs on the EDT

    public IncidentResponseTask(DispatchManager manager,
                                String incidentId,
                                long durationMillis,
                                Consumer<String> messageSink,
                                Runnable onFinished) {
        this.manager = manager;
        this.incidentId = incidentId;
        this.durationMillis = durationMillis;
        this.messageSink = messageSink;
        this.onFinished = onFinished;
    }

    @Override
    public void run() {
        String finalMessage;
        try {
            // 1. indicate that handling has started
            postMessage("Incident " + incidentId + " is being handled...");

            // 2. simulated handling period (in the background thread)
            Thread.sleep(durationMillis);

            // 3. resolve using the existing, synchronized model operation
            manager.resolveIncident(incidentId);
            finalMessage = "Incident " + incidentId + " resolved.";

        } catch (InterruptedException e) {
            // Interrupted while sleeping: do not resolve. The incident stays
            // ASSIGNED and its unit stays busy, so the model remains
            // consistent and the response can be started again.
            Thread.currentThread().interrupt();
            finalMessage = "Response simulation for " + incidentId
                    + " was interrupted; incident remains ASSIGNED.";

        } catch (RuntimeException e) {
            // e.g. the incident was changed by someone else meanwhile
            finalMessage = "Response simulation for " + incidentId
                    + " failed: " + e.getMessage();
        }

        // 4. request a GUI update on the event-dispatch thread, then show
        //    the final message (the refresh rewrites the text area first)
        SwingUtilities.invokeLater(onFinished);
        postMessage(finalMessage);
    }

    private void postMessage(String text) {
        SwingUtilities.invokeLater(() -> messageSink.accept(text));
    }
}
