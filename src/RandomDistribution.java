import java.util.Random;

abstract class RandomDistribution {

    protected final Random rng;

    protected RandomDistribution(Random rng) {
        this.rng = rng;
    }

    abstract double sample();
}
