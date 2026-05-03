public class Car extends Vehicle {

    private static final int maxPeople = 6;

    public Car(String name, int people, int start) {
        super(name, people, start);
    }

    public static int getMaxPeople() {
        return maxPeople;
    }
}
