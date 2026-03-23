import java.util.Objects;

public class VehicleDetail {
    private final String registrationNumber;
    private final String ownerName;
    private final String vehicleCategory;

    public VehicleDetail(String registrationNumber, String ownerName, String vehicleCategory) {
        this.registrationNumber = Objects.requireNonNull(registrationNumber, "registrationNumber cannot be null");
        this.ownerName = Objects.requireNonNull(ownerName, "ownerName cannot be null");
        this.vehicleCategory = Objects.requireNonNull(vehicleCategory, "vehicleCategory cannot be null");
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getVehicleCategory() {
        return vehicleCategory;
    }

    @Override
    public String toString() {
        return "VehicleDetail{" +
                "registrationNumber='" + registrationNumber + '\'' +
                ", ownerName='" + ownerName + '\'' +
                ", vehicleCategory='" + vehicleCategory + '\'' +
                '}';
    }
}
