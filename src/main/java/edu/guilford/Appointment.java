package edu.guilford;

import java.math.BigDecimal;
import java.util.List;

public class Appointment {
    private final String id;
    private final String customerUsername;
    private final String barber;
    private final String date;
    private final String timeSlot;
    private final String packageName;
    private final List<String> addOns;
    private final BigDecimal total;

    public Appointment(String id, String customerUsername, String barber, String date,
                       String timeSlot, String packageName, List<String> addOns, BigDecimal total) {
        this.id = id;
        this.customerUsername = customerUsername;
        this.barber = barber;
        this.date = date;
        this.timeSlot = timeSlot;
        this.packageName = packageName;
        this.addOns = addOns;
        this.total = total;
    }

    public String getId() { return id; }
    public String getCustomerUsername() { return customerUsername; }
    public String getBarber() { return barber; }
    public String getDate() { return date; }
    public String getTimeSlot() { return timeSlot; }
    public String getPackageName() { return packageName; }
    public List<String> getAddOns() { return addOns; }
    public BigDecimal getTotal() { return total; }

    public String toCsvRow() {
        String addOnStr = addOns.isEmpty() ? "None" : String.join(";", addOns);
        return String.join(",", id, customerUsername, barber, date, timeSlot, packageName, addOnStr, total.toString());
    }

    public static Appointment fromCsvRow(String row) {
        String[] parts = row.split(",");
        List<String> parsedAddOns = parts[6].equals("None") ? List.of() : List.of(parts[6].split(";"));
        return new Appointment(
            parts[0], parts[1], parts[2], parts[3],
            parts[4], parts[5], parsedAddOns, new BigDecimal(parts[7])
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s @ %s | Barber: %s | %s ($%s)",
                date, timeSlot, id, barber, packageName, total);
    }
}