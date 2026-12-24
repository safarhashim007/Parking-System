import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ParkingLotTest {
    @TempDir Path tempDir;

    private ParkingLot lot() {
        return new ParkingLot(new ParkingDatabase(tempDir.resolve("test.db")));
    }

    @Test void allocatesFirstAvailableSlotByVehicleType() {
        ParkingLot lot = lot();
        assertEquals(1, lot.parkVehicleAndGetTicket(new TwoWheeler("A", "Test")).getSlotNumber());
        assertEquals(2, lot.parkVehicleAndGetTicket(new TwoWheeler("B", "Test")).getSlotNumber());
        assertEquals(1, lot.parkVehicleAndGetTicket(new FourWheeler("C", "Test")).getSlotNumber());
        assertEquals(8, lot.getAvailableTwoWheelerSlots());
        assertEquals(4, lot.getAvailableFourWheelerSlots());
    }

    @Test void rejectsDuplicateVehicle() {
        ParkingLot lot = lot();
        assertNotNull(lot.parkVehicleAndGetTicket(new TwoWheeler("A", "Test")));
        assertNull(lot.parkVehicleAndGetTicket(new TwoWheeler("a", "Test")));
        assertEquals(9, lot.getAvailableTwoWheelerSlots());
    }

    @Test void rejectsFullLotAndReusesReleasedSlot() {
        ParkingLot lot = lot();
        for (int i = 1; i <= 5; i++) {
            assertEquals(i, lot.parkVehicleAndGetTicket(new FourWheeler("CAR" + i, "Test")).getSlotNumber());
        }
        assertNull(lot.parkVehicleAndGetTicket(new FourWheeler("OVERFLOW", "Test")));
        assertEquals(0, lot.getAvailableFourWheelerSlots());
        assertNotNull(lot.exitVehicleAndGetTicket("CAR2"));
        assertEquals(2, lot.parkVehicleAndGetTicket(new FourWheeler("NEW", "Test")).getSlotNumber());
        assertEquals(0, lot.getAvailableFourWheelerSlots());
    }

    @Test void restoresOccupiedSlotsAfterRestart() {
        ParkingLot first = lot();
        first.parkVehicleAndGetTicket(new TwoWheeler("A", "Test"));
        ParkingLot reopened = lot();
        assertEquals(9, reopened.getAvailableTwoWheelerSlots());
        assertEquals(2, reopened.parkVehicleAndGetTicket(new TwoWheeler("B", "Test")).getSlotNumber());
    }
}
