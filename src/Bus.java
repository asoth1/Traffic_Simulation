public class Bus extends Vehicle {

    private static final int maxPeople = 20;

    public Bus(String name, int people, int start) {
        super(name, people, start);
    }

    public static int getMaxPeople() {
        return maxPeople;
    }
}
