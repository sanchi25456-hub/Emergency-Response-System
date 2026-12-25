import java.util.Comparator;

public class UnitDistanceComparator implements Comparator<ResponseUnit> {

    @Override
    public int compare(ResponseUnit first, ResponseUnit second) {

        int byDistance = Double.compare(
                second.getTotalDistanceTravelled(),
                first.getTotalDistanceTravelled());

        if (byDistance != 0) {
            return byDistance;
        }

        return first.getId().compareTo(second.getId());
    }
}
