package ua.fitness.model;

public enum MembershipType {
    STANDARD(1.0),
    PREMIUM(1.5),
    VIP(2.0),
    STUDENT(0.8);

    private final double priceFactor;

    MembershipType(double priceFactor) {
        this.priceFactor=priceFactor;
    }

    public double getPriceFactor() {
        return priceFactor;
    }
}