package com.parking.service;

import com.parking.exception.InvalidVehicleException;
import com.parking.exception.SlotUnavailableException;
import com.parking.exception.TicketNotFoundException;
import com.parking.exception.VehicleAlreadyParkedException;
import com.parking.model.Car;
import com.parking.model.ElectricVehicle;
import com.parking.model.ParkingSlot;
import com.parking.model.ParkingTicket;
import com.parking.model.Receipt;
import com.parking.model.TwoWheeler;
import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.tariff.StandardTariffStrategy;
import com.parking.tariff.TariffStrategy;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Core controller managing parking lot floors, slot allocation, occupancy tracking,
 * tariff strategy execution, and checkout billing history.
 * Fully decoupled from any UI framework for clean OOP modularity.
 */
public class ParkingLotController {
    private static final int DEFAULT_FLOORS = 2;
    private static final int SLOTS_PER_TYPE_PER_FLOOR = 4;

    private final List<ParkingSlot> slots;
    private final Map<String, ParkingTicket> activeTicketsById;
    private final Map<String, ParkingTicket> activeTicketsByRegNo;
    private final List<ParkingTicket> completedTickets;
    private final ParkingLogManager logManager;
    private final File autoLogFile;

    private TariffStrategy tariffStrategy;
    private boolean allowEvOverflowToCar;
    private int ticketSequence;
    private double totalRevenue;

    public ParkingLotController() {
        this(DEFAULT_FLOORS, SLOTS_PER_TYPE_PER_FLOOR, new StandardTariffStrategy());
    }

    public ParkingLotController(int floors, int slotsPerTypePerFloor, TariffStrategy initialStrategy) {
        this.slots = new ArrayList<ParkingSlot>();
        this.activeTicketsById = new LinkedHashMap<String, ParkingTicket>();
        this.activeTicketsByRegNo = new LinkedHashMap<String, ParkingTicket>();
        this.completedTickets = new ArrayList<ParkingTicket>();
        this.logManager = new ParkingLogManager();
        this.autoLogFile = new File("parking_history.csv");
        this.tariffStrategy = (initialStrategy == null) ? new StandardTariffStrategy() : initialStrategy;
        this.allowEvOverflowToCar = true;
        this.ticketSequence = 1001;
        this.totalRevenue = 0.0;

        initializeSlots(floors, slotsPerTypePerFloor);
    }

    private void initializeSlots(int floors, int slotsPerTypePerFloor) {
        for (int floor = 1; floor <= floors; floor++) {
            for (VehicleType type : VehicleType.values()) {
                for (int num = 1; num <= slotsPerTypePerFloor; num++) {
                    String slotId = String.format("F%d-%s-%02d", floor, type.getCodePrefix(), num);
                    boolean hasCharger = (type == VehicleType.EV);
                    slots.add(new ParkingSlot(slotId, floor, type, hasCharger));
                }
            }
        }
    }

    /**
     * Populates realistic demo vehicles with backdated entry times so occupancy
     * and billing calculations can be demonstrated immediately at startup.
     */
    public synchronized void seedDemoData() {
        if (!activeTicketsById.isEmpty()) {
            return;
        }
        try {
            LocalDateTime now = LocalDateTime.now();
            parkVehicle(new TwoWheeler("KA01MH2045", "Aarav Sharma", "9845011223", true, now.minusMinutes(135)));
            parkVehicle(new Car("KA05NB7788", "Priya Nair", "9900112233", false, now.minusMinutes(190)));
            parkVehicle(new ElectricVehicle("KA03EV4096", "Rohan Kulkarni", "9880123456", true, now.minusMinutes(95)));
            parkVehicle(new Car("KA04SC3312", "Meera Iyer", "9741098765", true, now.minusMinutes(50)));
            parkVehicle(new TwoWheeler("KA51JK8821", "Vikram Reddy", "9611223344", false, now.minusMinutes(10)));
        } catch (Exception ignored) {
            // Demo seed failures should never prevent application startup.
        }
    }

    public synchronized TariffStrategy getTariffStrategy() {
        return tariffStrategy;
    }

    public synchronized void setTariffStrategy(TariffStrategy tariffStrategy) {
        if (tariffStrategy != null) {
            this.tariffStrategy = tariffStrategy;
        }
    }

    public synchronized boolean isAllowEvOverflowToCar() {
        return allowEvOverflowToCar;
    }

    public synchronized void setAllowEvOverflowToCar(boolean allowEvOverflowToCar) {
        this.allowEvOverflowToCar = allowEvOverflowToCar;
    }

    /**
     * Allocates the nearest compatible available slot and issues a ParkingTicket.
     */
    public synchronized ParkingTicket parkVehicle(Vehicle vehicle)
            throws InvalidVehicleException, VehicleAlreadyParkedException, SlotUnavailableException {
        if (vehicle == null) {
            throw new InvalidVehicleException("Vehicle details cannot be null.");
        }
        String regNo = vehicle.getRegistrationNumber();
        if (activeTicketsByRegNo.containsKey(regNo)) {
            ParkingTicket existing = activeTicketsByRegNo.get(regNo);
            throw new VehicleAlreadyParkedException(
                    "Vehicle " + regNo + " is already parked at slot "
                            + existing.getSlot().getSlotId() + " (Ticket " + existing.getTicketId() + ").");
        }

        ParkingSlot allocatedSlot = findNearestAvailableSlot(vehicle);
        if (allocatedSlot == null) {
            throw new SlotUnavailableException(
                    "No available slot found for " + vehicle.getVehicleType().getDisplayName() + ".");
        }

        allocatedSlot.assignVehicle(vehicle);
        String ticketId = "SP-" + (ticketSequence++);
        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, allocatedSlot);
        activeTicketsById.put(ticketId, ticket);
        activeTicketsByRegNo.put(regNo, ticket);
        return ticket;
    }

    /**
     * First searches strictly matching dedicated bays (lowest floor, lowest slot number),
     * then optionally allows non-charging EVs to overflow into Car bays.
     */
    private ParkingSlot findNearestAvailableSlot(Vehicle vehicle) {
        for (ParkingSlot slot : slots) {
            if (slot.isAvailable() && slot.getAllowedType() == vehicle.getVehicleType()
                    && slot.isCompatible(vehicle, false)) {
                return slot;
            }
        }
        if (allowEvOverflowToCar && vehicle instanceof ElectricVehicle) {
            for (ParkingSlot slot : slots) {
                if (slot.isAvailable() && slot.isCompatible(vehicle, true)) {
                    return slot;
                }
            }
        }
        return null;
    }

    public synchronized ParkingTicket findActiveTicket(String query) throws TicketNotFoundException {
        if (query == null || query.trim().isEmpty()) {
            throw new TicketNotFoundException("Please enter a Ticket ID or Vehicle Registration Number.");
        }
        String key = query.trim().toUpperCase().replaceAll("\\s+", "");
        ParkingTicket byId = activeTicketsById.get(key);
        if (byId != null) {
            return byId;
        }
        ParkingTicket byReg = activeTicketsByRegNo.get(key);
        if (byReg != null) {
            return byReg;
        }
        throw new TicketNotFoundException("No active parked vehicle found for: " + query.trim());
    }

    public synchronized Receipt previewBill(String query, LocalDateTime exitTime)
            throws TicketNotFoundException {
        ParkingTicket ticket = findActiveTicket(query);
        return tariffStrategy.calculateReceipt(ticket, exitTime);
    }

    public synchronized Receipt checkoutVehicle(String ticketId,
                                                  LocalDateTime exitTime,
                                                  String paymentMethod)
            throws TicketNotFoundException {
        ParkingTicket ticket = findActiveTicket(ticketId);
        Receipt receipt = tariffStrategy.calculateReceipt(ticket, exitTime);

        ticket.markPaid(receipt, paymentMethod);
        ticket.getSlot().releaseVehicle();

        activeTicketsById.remove(ticket.getTicketId());
        activeTicketsByRegNo.remove(ticket.getVehicle().getRegistrationNumber());
        completedTickets.add(ticket);
        totalRevenue += receipt.getGrandTotal();

        try {
            logManager.appendTransactionToCsv(ticket, autoLogFile);
        } catch (IOException ignored) {
            // Keep checkout atomic even if disk log write fails (e.g., read-only directory).
        }
        return receipt;
    }

    public synchronized void setSlotMaintenance(String slotId, boolean underMaintenance)
            throws SlotUnavailableException {
        ParkingSlot slot = findSlotById(slotId);
        if (slot == null) {
            throw new SlotUnavailableException("Unknown slot ID: " + slotId);
        }
        slot.setMaintenance(underMaintenance);
    }

    public synchronized ParkingSlot findSlotById(String slotId) {
        for (ParkingSlot slot : slots) {
            if (slot.getSlotId().equalsIgnoreCase(slotId)) {
                return slot;
            }
        }
        return null;
    }

    public synchronized List<ParkingSlot> getAllSlots() {
        return Collections.unmodifiableList(new ArrayList<ParkingSlot>(slots));
    }

    public synchronized List<ParkingSlot> getSlotsForFloor(int floorNumber) {
        List<ParkingSlot> result = new ArrayList<ParkingSlot>();
        for (ParkingSlot slot : slots) {
            if (slot.getFloorNumber() == floorNumber) {
                result.add(slot);
            }
        }
        return result;
    }

    public synchronized List<ParkingTicket> getActiveTickets() {
        return Collections.unmodifiableList(new ArrayList<ParkingTicket>(activeTicketsById.values()));
    }

    public synchronized List<ParkingTicket> getCompletedTickets() {
        return Collections.unmodifiableList(new ArrayList<ParkingTicket>(completedTickets));
    }

    public synchronized OccupancyStats getOccupancyStats() {
        Map<VehicleType, Integer> totalByType = new EnumMap<VehicleType, Integer>(VehicleType.class);
        Map<VehicleType, Integer> occupiedByType = new EnumMap<VehicleType, Integer>(VehicleType.class);
        Map<VehicleType, Integer> availableByType = new EnumMap<VehicleType, Integer>(VehicleType.class);

        for (VehicleType t : VehicleType.values()) {
            totalByType.put(t, 0);
            occupiedByType.put(t, 0);
            availableByType.put(t, 0);
        }

        int occupied = 0;
        int available = 0;
        int maintenance = 0;

        for (ParkingSlot slot : slots) {
            VehicleType type = slot.getAllowedType();
            totalByType.put(type, totalByType.get(type) + 1);

            if (slot.isOccupied()) {
                occupied++;
                occupiedByType.put(type, occupiedByType.get(type) + 1);
            } else if (slot.isAvailable()) {
                available++;
                availableByType.put(type, availableByType.get(type) + 1);
            } else {
                maintenance++;
            }
        }

        return new OccupancyStats(
                slots.size(),
                occupied,
                available,
                maintenance,
                Math.round(totalRevenue * 100.0) / 100.0,
                completedTickets.size(),
                totalByType,
                occupiedByType,
                availableByType
        );
    }

    public synchronized void exportHistoryCsv(File targetFile) throws IOException {
        logManager.exportTransactionsToCsv(completedTickets, targetFile);
    }

    public synchronized void saveReceiptText(String receiptText, File targetFile) throws IOException {
        logManager.saveTextReceipt(receiptText, targetFile);
    }

    public int getFloorCount() {
        int maxFloor = 0;
        for (ParkingSlot slot : slots) {
            if (slot.getFloorNumber() > maxFloor) {
                maxFloor = slot.getFloorNumber();
            }
        }
        return maxFloor;
    }
}
