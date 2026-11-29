package eventstream.aggregate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

//shared math helpers used by the aggregators. All lists passed in must be non-empty
public final class Stats {

    private Stats() {
        // never instantiated
    }

    public static double mean(List<Double> values) {
        double sum = 0;


        for (double v : values) {
            sum += v;
        }

        return sum / values.size();
    }

    //median of list
    public static double median(List<Double> sorted) {
        int n = sorted.size();

        if (n % 2 == 1) {
            return sorted.get(n / 2);
        }

        return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    // standard deviation
    public static double populationStdDev(List<Double> values) {
        double mean = mean(values);
        double sumOfSquares = 0;
        
        for (double v : values) {
            sumOfSquares += (v - mean) * (v - mean);
        }

        return Math.sqrt(sumOfSquares / values.size());
    }

         //index = ceil(p/100 * N) - 1, computed with integer math to avoid floating-point surprises.
     
    public static int percentile(List<Integer> sorted, int p) {
        int n = sorted.size();
        int rank = (p * n + 99) / 100;          // same as ceil(p * n / 100.0), but exact
        int index = Math.max(rank - 1, 0);

        return sorted.get(index);
    }

    // round to 1 decimal place
    public static double round1(double value) {

        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}