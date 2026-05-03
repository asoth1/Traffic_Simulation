public class Vehicle {

    private final int amountOfPeople;
    private final int startNum;
    private final String name;

    public Vehicle(String name, int people, int start) {
        this.name = name;
        this.amountOfPeople = people;
        this.startNum = start;
    }

    public int getAmountOfPeople() {
        return amountOfPeople;
    }
}
