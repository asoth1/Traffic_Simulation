public class NewRoad {

    private final Vehicle[] roadQueue;
    private final double serviceTime;
    private double endServiceTime;
    private int numberInQueue = 0;

    public NewRoad(int length, double timeItTakes) {
        roadQueue = new Vehicle[length];
        serviceTime = timeItTakes;
    }

    public boolean enqueue(Vehicle vehicle, double currentTime) {
        if (numberInQueue == roadQueue.length) {
            return false;
        }
        // Re-anchor end-of-service when entering an empty queue, otherwise
        // endServiceTime is stale from a prior cycle.
        if (numberInQueue == 0) {
            endServiceTime = currentTime + serviceTime;
        }
        roadQueue[0] = vehicle;
        numberInQueue++;
        return true;
    }

    public boolean hasRoom() {
        return numberInQueue < roadQueue.length;
    }

    // Caller hits this when a vehicle is ready to leave but the next cell is full;
    // the vehicle stays put and we push end-of-service forward so we re-check later.
    public void delayService() {
        endServiceTime += serviceTime;
    }

    private Vehicle dequeue() {
        if (numberInQueue == 0) {
            throw new IllegalStateException("dequeue() called on empty NewRoad");
        }
        Vehicle vehicle = roadQueue[0];
        roadQueue[0] = null;
        numberInQueue--;
        return vehicle;
    }

    public Vehicle endService() {
        Vehicle vehicle = dequeue();
        endServiceTime += serviceTime;
        return vehicle;
    }

    public double getEndTime() {
        if (numberInQueue == 0) {
            return Double.MAX_VALUE;
        }
        return endServiceTime;
    }
}
