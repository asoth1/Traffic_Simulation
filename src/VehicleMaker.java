import java.util.Random;

public class VehicleMaker {

    // Resolution of the discrete probability draw — chooseVehicle() rolls 0..value-1.
    private final int value = 100;

    private final int car = 0;
    private final int bus = 1;
    private int counter = 0;
    private final double toll;
    private final Random rng;

    public VehicleMaker(double toll, Random rng) {
        this.toll = toll;
        this.rng = rng;
    }

    public Vehicle createVehicle() {
        counter++;
        if (chooseVehicle() == car) {
            return new Car("Car", rng.nextInt(Car.getMaxPeople() + 1), rng.nextInt(8));
        }
        return new Bus("Bus", rng.nextInt(7, Bus.getMaxPeople() + 1), rng.nextInt(8));
    }

    // Probability of Car decays as toll rises: toll=0 → ~100% Car, toll=1 → 50/50, toll=∞ → all Bus.
    private int chooseVehicle() {
        double chance = value / (1.0 + toll);
        int person = rng.nextInt(value);
        return person < chance ? car : bus;
    }

    public int getCounter() {
        return counter;
    }
}
