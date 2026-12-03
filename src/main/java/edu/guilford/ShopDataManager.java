package edu.guilford;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ShopDataManager {
    private static final String APPOINTMENTS_FILE = "appointments.csv";
    private static final String BLOCKED_SLOTS_FILE = "blocked_slots.csv";
    private static final String USERS_FILE = "users.csv";

    private final List<Appointment> appointments = new ArrayList<>();
    private final Set<String> blockedSlots = new HashSet<>(); // Format: "Barber|Date|Time"
    private final Map<String, String> customerPasswords = new HashMap<>();

    public final List<String> barbers = List.of("Fade Master Mike", "Classic Chris", "Fresh Cut Fran");
    public final List<String> timeSlots = List.of("10:00 AM", "11:30 AM", "1:00 PM", "2:30 PM", "4:00 PM");

    public ShopDataManager() {
        loadData();
        seedDefaultDataIfEmpty();
    }

    private void loadData() {
        try {
            if (Files.exists(Path.of(USERS_FILE))) {
                for (String line : Files.readAllLines(Path.of(USERS_FILE))) {
                    if (!line.isBlank()) {
                        String[] p = line.split(",");
                        if (p.length == 2) customerPasswords.put(p[0], p[1]);
                    }
                }
            }
            if (Files.exists(Path.of(APPOINTMENTS_FILE))) {
                for (String line : Files.readAllLines(Path.of(APPOINTMENTS_FILE))) {
                    if (!line.isBlank()) appointments.add(Appointment.fromCsvRow(line));
                }
            }
            if (Files.exists(Path.of(BLOCKED_SLOTS_FILE))) {
                for (String line : Files.readAllLines(Path.of(BLOCKED_SLOTS_FILE))) {
                    if (!line.isBlank()) blockedSlots.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    private void seedDefaultDataIfEmpty() {
        if (customerPasswords.isEmpty()) {
            registerCustomer("alex", "1234");
            registerCustomer("jordan", "1234");
        }
        if (appointments.isEmpty()) {
            addAppointment(new Appointment("APT-101", "alex", "Fade Master Mike", "2026-12-04",
                    "10:00 AM", "Fade", List.of("Hot Towel"), new BigDecimal("40.25")));
            addAppointment(new Appointment("APT-102", "jordan", "Classic Chris", "2026-12-04",
                    "1:00 PM", "Beard Trim", List.of("Shampoo", "Hair Enhancement"), new BigDecimal("36.80")));
        }
    }

    public boolean authenticateCustomer(String username, String password) {
        return password.equals(customerPasswords.get(username.toLowerCase()));
    }

    public boolean registerCustomer(String username, String password) {
        String key = username.toLowerCase().trim();
        if (key.isEmpty() || customerPasswords.containsKey(key)) return false;
        customerPasswords.put(key, password);
        saveUsers();
        return true;
    }

    public boolean isSlotAvailable(String barber, String date, String time) {
        String key = barber + "|" + date + "|" + time;
        if (blockedSlots.contains(key)) return false;
        return appointments.stream().noneMatch(a ->
                a.getBarber().equals(barber) && a.getDate().equals(date) && a.getTimeSlot().equals(time));
    }

    public void setSlotBlocked(String barber, String date, String time, boolean block) {
        String key = barber + "|" + date + "|" + time;
        if (block) blockedSlots.add(key);
        else blockedSlots.remove(key);
        saveBlockedSlots();
    }

    public Set<String> getBlockedSlots() {
        return Collections.unmodifiableSet(blockedSlots);
    }

    public void addAppointment(Appointment apt) {
        appointments.add(apt);
        saveAppointments();
    }

    public List<Appointment> getAllAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public List<Appointment> getAppointmentsForCustomer(String username) {
        return appointments.stream()
                .filter(a -> a.getCustomerUsername().equalsIgnoreCase(username))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsForBarber(String barber) {
        return appointments.stream()
                .filter(a -> a.getBarber().equalsIgnoreCase(barber))
                .collect(Collectors.toList());
    }

    public String exportManagerSummary(String filename) throws IOException {
        BigDecimal totalRevenue = appointments.stream()
                .map(Appointment::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> lines = new ArrayList<>();
        lines.add("JDCUTZ BARBERSHOP MANAGER SUMMARY REPORT");
        lines.add("Total Bookings: " + appointments.size());
        lines.add("Total Revenue: $" + totalRevenue);
        lines.add("--------------------------------------------------");
        lines.add("ID,Customer,Barber,Date,Time,Package,AddOns,Total");
        for (Appointment a : appointments) {
            lines.add(a.toCsvRow());
        }
        Files.write(Path.of(filename), lines);
        return Path.of(filename).toAbsolutePath().toString();
    }

 private void saveAppointments() {
        try {
            List<String> lines = appointments.stream().map(Appointment::toCsvRow).collect(Collectors.toList());
            Files.write(Path.of(APPOINTMENTS_FILE), lines);
        } catch (IOException e) {
            System.err.println("Error saving appointments: " + e.getMessage()); // Replaced e.printStackTrace()
        }
    }

    private void saveUsers() {
        try {
            List<String> lines = customerPasswords.entrySet().stream()
                    .map(e -> e.getKey() + "," + e.getValue())
                    .collect(Collectors.toList());
            Files.write(Path.of(USERS_FILE), lines);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage()); // Replaced e.printStackTrace()
        }
    }

   private void saveBlockedSlots() {
        try {
            Files.write(Path.of(BLOCKED_SLOTS_FILE), blockedSlots);
        } catch (IOException e) {
            System.err.println("Error saving blocked slots: " + e.getMessage());
        }
    }
} 