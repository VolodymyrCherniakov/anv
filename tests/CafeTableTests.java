import cafe.table.CafeTable;
import cafe.table.TableState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CafeTableTests {

  @Test
  @DisplayName("New table should initially be AVAILABLE")
  void testInitialStateIsAvailable() {
    CafeTable table = new CafeTable();

    assertEquals(TableState.AVAILABLE, table.getStatus());
  }

  @Test
  @DisplayName("Available table can be reserved and stays RESERVED before 10 minutes")
  void testReserveAndStayReservedBeforeLimit() {
    CafeTable table = new CafeTable();

    table.reserve(LocalTime.of(10, 0));

    assertEquals(TableState.RESERVED, table.getStatus(LocalTime.of(10, 5)));
    assertEquals(TableState.RESERVED, table.getStatus(LocalTime.of(10, 9, 59)));
  }

  @Test
  @DisplayName("Reservation should automatically expire after 10 minutes")
  void testReservationExpiresAfterTenMinutes() {
    CafeTable table = new CafeTable();

    table.reserve(LocalTime.of(10, 0));

    assertEquals(TableState.AVAILABLE, table.getStatus(LocalTime.of(10, 10)));
  }

  @Test
  @DisplayName("Available table can be occupied directly and stays OCCUPIED before 2 hours")
  void testOccupyDirectlyAndStayOccupiedBeforeLimit() {
    CafeTable table = new CafeTable();

    table.occupy(LocalTime.of(12, 0));

    assertEquals(TableState.OCCUPIED, table.getStatus(LocalTime.of(13, 30)));
    assertEquals(TableState.OCCUPIED, table.getStatus(LocalTime.of(13, 59, 59)));
  }

  @Test
  @DisplayName("Occupied table should automatically become AVAILABLE after 2 hours")
  void testOccupationExpiresAfterTwoHours() {
    CafeTable table = new CafeTable();

    table.occupy(LocalTime.of(12, 0));

    assertEquals(TableState.AVAILABLE, table.getStatus(LocalTime.of(14, 0)));
  }

  @Test
  @DisplayName("Table can be occupied using current system time")
  void testOccupyWithCurrentSystemTime() {
    CafeTable table = new CafeTable();

    table.occupy();

    assertEquals(TableState.OCCUPIED, table.getStatus());
  }

  @Test
  @DisplayName("Reserved table can be occupied within the reservation window")
  void testReservedTableCanBeOccupied() {
    CafeTable table = new CafeTable();

    table.reserve(LocalTime.of(10, 0));
    table.occupy(LocalTime.of(10, 5));

    assertEquals(TableState.OCCUPIED, table.getStatus(LocalTime.of(10, 30)));
  }

  @Test
  @DisplayName("Reserved table can be released to cancel the reservation")
  void testReservedTableCanBeReleased() {
    CafeTable table = new CafeTable();

    table.reserve(LocalTime.now());
    table.release();

    assertEquals(TableState.AVAILABLE, table.getStatus());
  }

  @Test
  @DisplayName("Occupied table can be released")
  void testOccupiedTableCanBeReleased() {
    CafeTable table = new CafeTable();

    table.occupy();
    table.release();

    assertEquals(TableState.AVAILABLE, table.getStatus());
  }

  @Test
  @DisplayName("Expired reservation can be reserved again without calling getStatus first")
  void testExpiredReservationCanBeReservedAgainDirectly() {
    CafeTable table = new CafeTable();

    table.reserve(LocalTime.of(10, 0));
    table.reserve(LocalTime.of(10, 10));

    assertEquals(TableState.RESERVED, table.getStatus(LocalTime.of(10, 15)));
  }

  @Test
  @DisplayName("Expired occupation can be reserved or occupied again without calling getStatus first")
  void testExpiredOccupationCanBeReusedDirectly() {
    CafeTable table = new CafeTable();

    table.occupy(LocalTime.of(12, 0));
    table.reserve(LocalTime.of(14, 0));

    assertEquals(TableState.RESERVED, table.getStatus(LocalTime.of(14, 5)));
  }

  @Test
  @DisplayName("Reserving an already reserved table should throw IllegalStateException")
  void testCannotReserveAlreadyReservedTable() {
    CafeTable table = new CafeTable();
    table.reserve(LocalTime.of(10, 0));

    assertThrows(IllegalStateException.class, () -> table.reserve(LocalTime.of(10, 5)));
  }

  @Test
  @DisplayName("Reserving an occupied table should throw IllegalStateException")
  void testCannotReserveOccupiedTable() {
    CafeTable table = new CafeTable();
    table.occupy(LocalTime.of(12, 0));

    assertThrows(IllegalStateException.class, () -> table.reserve(LocalTime.of(12, 30)));
  }

  @Test
  @DisplayName("Occupying an already occupied table should throw IllegalStateException")
  void testCannotOccupyAlreadyOccupiedTable() {
    CafeTable table = new CafeTable();
    table.occupy(LocalTime.of(12, 0));

    assertThrows(IllegalStateException.class, () -> table.occupy(LocalTime.of(12, 30)));
  }

  @Test
  @DisplayName("Releasing an already available table should throw IllegalStateException")
  void testCannotReleaseAvailableTable() {
    CafeTable table = new CafeTable();

    assertThrows(IllegalStateException.class, table::release);
  }

}
