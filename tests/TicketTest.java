import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketTest {
    private final LocalDateTime entry = LocalDateTime.of(2026, 1, 1, 10, 0);

    private Ticket ticket(Vehicle vehicle, long minutes) {
        Ticket ticket = new Ticket("TKT-0001", vehicle, 1, entry);
        ticket.markExit(entry.plusMinutes(minutes));
        return ticket;
    }

    @Test void minimumOneHour() {
        assertEquals(10.0, ticket(new TwoWheeler("A", "Test"), 0).calculateCharge());
    }

    @Test void exactHour() {
        assertEquals(20.0, ticket(new FourWheeler("B", "Test"), 60).calculateCharge());
    }

    @Test void partialHourRoundsUp() {
        assertEquals(15.0, ticket(new TwoWheeler("A", "Test"), 61).calculateCharge());
        assertEquals(40.0, ticket(new FourWheeler("B", "Test"), 121).calculateCharge());
    }

    @Test void monthlyPassWaivesCharge() {
        Ticket ticket = ticket(new FourWheeler("B", "Test"), 121);
        ticket.setMonthlyPass(true);
        assertEquals(0.0, ticket.calculateCharge());
    }
}
