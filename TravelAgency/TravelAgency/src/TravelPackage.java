/**
 * TravelPackage
 * Purpose: a simple "box" that holds the details of one travel package
 * (one row of the packages table).
 */
public class TravelPackage {

    private int packageId;
    private String packageName;
    private String destination;
    private int durationDays;
    private double price;
    private String description;

    public TravelPackage(int packageId, String packageName, String destination,
                         int durationDays, double price, String description) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.destination = destination;
        this.durationDays = durationDays;
        this.price = price;
        this.description = description;
    }

    public int getPackageId() {
        return packageId;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getDestination() {
        return destination;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }
}
