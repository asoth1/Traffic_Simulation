import java.util.Random;

public class ArrivalProcess {

    private double nextArrivalTime;
    private final VehicleMaker vehicleCreator;
    private final ExponentialDistribution arrivalTimeDistribution;

    public ArrivalProcess(int lambda, double toll, Random rng) {
        arrivalTimeDistribution = new ExponentialDistribution(lambda, rng);
        vehicleCreator = new VehicleMaker(toll, rng);
        nextArrivalTime = arrivalTimeDistribution.sample();
    }

    public Vehicle getVehicle(double currentTime) {
        nextArrivalTime = currentTime + arrivalTimeDistribution.sample();
        return vehicleCreator.createVehicle();
    }

    public double nextArrivalTime() {
        return nextArrivalTime;
    }

    public int getVehicleCount() {
        return vehicleCreator.getCounter();
    }
}
