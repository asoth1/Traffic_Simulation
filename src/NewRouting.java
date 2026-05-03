import java.util.Map;
import java.util.Random;

public class NewRouting {

    // `final` on an array reference doesn't protect contents — kept private; accessors return clones.
    private static final int[] OFFS = {205, 207, 149, 199, 201, 203, 99, 49};
    private static final int[] ONS  = {204, 206, 100, 150, 40, 42, 50, 0};

    // Cells where the road forks into three options.
    private static final Map<Integer, int[]> THREE_WAY_EXITS = Map.of(
        14,  new int[]{ 65,  15, 201},
        44,  new int[]{ 95,  45, 203},
        164, new int[]{115, 165, 205},
        194, new int[]{145, 195, 207}
    );

    // On-ramp cell → mainline cell it merges into.
    private static final Map<Integer, Integer> ON_RAMP_DESTINATIONS = Map.of(
        200,   5,
        202,  35,
        204, 155,
        206, 185
    );

    // Lane geometry: each pair of parallel lanes is 50 cells apart.
    // Cells 0..48 and 100..148 are the "first" lane of their pair (lane-change goes +51).
    // Cells 50..98 and 150..198 are the "second" lane of their pair (lane-change goes -49).
    private static final int LANE_FORWARD     = 1;
    private static final int LANE_CHANGE_FWD  = 51;   // +50 (jump to parallel lane) +1 (forward)
    private static final int LANE_CHANGE_BACK = -49;  // -50 (jump back) +1 (forward)

    public static int[] getOffs() { return OFFS.clone(); }
    public static int[] getOns()  { return ONS.clone(); }

    private final Random rng;

    public NewRouting(Random rng) {
        this.rng = rng;
    }

    public int nextQueue(int lastQueue) {
        int[] threeWay = THREE_WAY_EXITS.get(lastQueue);
        if (threeWay != null) {
            return threeWay[rng.nextInt(3)];
        }

        Integer onRampDest = ON_RAMP_DESTINATIONS.get(lastQueue);
        if (onRampDest != null) {
            return onRampDest;
        }

        // Two-lane segment: each cell can advance straight or change lanes.
        if (rng.nextInt(2) == 0) {
            return lastQueue + LANE_FORWARD;
        }
        boolean firstLaneOfPair = (lastQueue < 49) || (lastQueue >= 99 && lastQueue < 149);
        return lastQueue + (firstLaneOfPair ? LANE_CHANGE_FWD : LANE_CHANGE_BACK);
    }

}
