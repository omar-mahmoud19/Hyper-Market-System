package Marketing;

public class AdvertisingChannel {
    private final String name;
    private final double cost;

    public AdvertisingChannel(String name, double cost) {
        this.name = name;
        this.cost = cost;
    }

    public String getName() { return name; }
    public double getCost() { return cost; }

    @Override
    public String toString() {
        return name + " (Cost: " + cost + ")";
    }
}
