import java.util.Comparator;

public class IncidentPriorityComparator implements Comparator<Incident> {

    @Override
    public int compare(Incident first, Incident second) {

        int byPriority = Double.compare(
                second.getPriorityWeight(),
                first.getPriorityWeight());

        if (byPriority != 0) {
            return byPriority;
        }

        int byDistance = Double.compare(
                first.getDistanceFromBase(),
                second.getDistanceFromBase());

        if (byDistance != 0) {
            return byDistance;
        }

        return first.getId().compareTo(second.getId());
    }
}
