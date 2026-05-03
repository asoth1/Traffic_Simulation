import java.util.ArrayList;
import java.util.Random;

public class Simulation {

    private final double time;
    private final double toll;

    // 207 cells = the fixed road topology encoded in NewRouting; changing this breaks routing.
    private final int totalQueuesFinal = 207;
    private final int[] leaveNum = NewRouting.getOffs();
    private final int[] onNum = NewRouting.getOns();

    private double currentTime = 0.0;
    private int queueIndex = 0;

    private NewRoad[] queueList = null;
    private final ArrayList<Vehicle> servedVehicles = new ArrayList<>();

    private final Random rng;
    ArrivalProcess arrival = null;
    NewRouting router;


    public Simulation(int lambda, double serviceTime, double toll) {
        this(lambda, serviceTime, toll, 0L);
    }

    public Simulation(int lambda, double serviceTime, double toll, long seed) {
        this.time = serviceTime;
        this.toll = toll;
        this.rng = new Random(seed);
        arrival = new ArrivalProcess(lambda, toll, rng);
        router = new NewRouting(rng);

        queueList = new NewRoad[totalQueuesFinal];
        genQueues(totalQueuesFinal);
    }

    private void genQueues(int totalQueue) {
        for (int i = 0; i < totalQueue; i++) {
            queueList[i] = new NewRoad(1, time);
        }
    }

    private double getNextEndTime() {
        double nextEndTime = Double.MAX_VALUE;
        for (int i = 0; i < queueList.length; i++) {
            if (queueList[i] == null) {
                continue;
            }
            if (queueList[i].getEndTime() < nextEndTime) {
                nextEndTime = queueList[i].getEndTime();
                queueIndex = i;
            }
        }
        return nextEndTime;
    }

    private boolean leaveNumCheck(int num) {
        for (int i = 0; i < leaveNum.length; i++) {
            if (num == leaveNum[i]) {
                return true;
            }
        }
        return false;
    }

    public void runSimulation(double duration) {
        // Seed one vehicle so getNextEndTime() has something to find on the first iteration.
        queueList[startPlace(onNum)].enqueue(arrival.getVehicle(currentTime), currentTime);

        while (currentTime < duration) {
            double queueTime = getNextEndTime();
            double arrivalTime = arrival.nextArrivalTime();

            if (queueTime < arrivalTime) {
                currentTime = queueTime;
                if (currentTime > duration) {
                    break;
                }

                // Pick the destination first so we can check capacity BEFORE dequeuing,
                // otherwise a vehicle headed into a full cell would be silently dropped.
                int nextQueueValue = router.nextQueue(queueIndex);

                if (leaveNumCheck(nextQueueValue)) {
                    Vehicle vehicle = queueList[queueIndex].endService();
                    recordVehicle(vehicle);
                }
                else if (queueList[nextQueueValue].hasRoom()) {
                    Vehicle vehicle = queueList[queueIndex].endService();
                    queueList[nextQueueValue].enqueue(vehicle, currentTime);
                }
                else {
                    // Downstream cell full — hold the vehicle and re-check on the next tick.
                    queueList[queueIndex].delayService();
                }
            }
            else {
                currentTime = arrivalTime;
                if (currentTime > duration) {
                    break;
                }
                queueList[startPlace(onNum)].enqueue(arrival.getVehicle(currentTime), currentTime);
            }
        }

        System.out.println("Simulation is over");
        stats();
    }

    private void recordVehicle(Vehicle vehicle) {
        servedVehicles.add(vehicle);
    }

    private void stats() {
        System.out.println("Vehicles served: " + servedVehicles.size());
        System.out.println("Vehicles created: " + arrival.getVehicleCount());
        System.out.println("Passengers carried by car: " + passengerCounterCar());
        System.out.println("Passengers carried by Bus: " + passengerCounterBus());
    }

    private int passengerCounterCar() {
        int total = 0;
        for (Vehicle v : servedVehicles) {
            if (v instanceof Car) {
                total += v.getAmountOfPeople();
            }
        }
        return total;
    }

    private int passengerCounterBus() {
        int total = 0;
        for (Vehicle v : servedVehicles) {
            if (v instanceof Bus) {
                total += v.getAmountOfPeople();
            }
        }
        return total;
    }

    private int startPlace(int[] place) {
        return place[rng.nextInt(place.length)];
    }
}
