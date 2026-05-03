import java.util.Random;

public class ExponentialDistribution extends RandomDistribution {

    private final int lambda;

    public ExponentialDistribution(int lambda, Random rng) {
        super(rng);
        this.lambda = lambda;
    }

    public double sample() {
        double u = rng.nextDouble();
        return -(Math.log(u) / lambda);
    }
}
