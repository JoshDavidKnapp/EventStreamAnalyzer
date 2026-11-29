package eventstream.aggregate;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatsTest {

    @Test
    void medianOfOddCountIsMiddleValue() {
        assertEquals(2.0, Stats.median(List.of(1.0, 2.0, 9.0)));
    }

    @Test
    void medianOfEvenCountAveragesMiddleTwo() {
        assertEquals(29.0, Stats.median(List.of(18.0, 28.0, 30.0, 35.0)));
    }

    @Test
    void percentileUsesNearestRank() {
        List<Integer> sorted = List.of(18, 28, 30, 35);

        assertEquals(28, Stats.percentile(sorted, 50));   // differs from the median (29) on purpose
        assertEquals(35, Stats.percentile(sorted, 90));
        assertEquals(35, Stats.percentile(sorted, 99));
    }

    @Test
    void populationStdDevDividesByN() {
        assertEquals(1.75, Stats.populationStdDev(List.of(21.5, 25.0)), 0.0001);
    }

    @Test
    void round1RoundsHalfUp() {
        assertEquals(23.3, Stats.round1(23.25));
        assertEquals(1.8, Stats.round1(1.75));
        assertEquals(45.0, Stats.round1(45.0));
    }
}