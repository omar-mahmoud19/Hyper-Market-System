package Admin;

public enum EmployeeType {
    ADMIN,
    MARKETING,
    INVENTORY,
    SELLER;
    public static EmployeeType fromString(String type) {
        if (type == null) return null;
        return switch (type.trim().toLowerCase()) {
            case "admin" -> ADMIN;
            case "marketing" -> MARKETING;
            case "inventory" -> INVENTORY;
            case "seller" -> SELLER;
            default -> null;
        };
    }
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}