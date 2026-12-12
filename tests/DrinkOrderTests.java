import cafe.drinks.Coffee;
import cafe.drinks.PreparableDrink;
import cafe.drinks.Tea;
import cafe.observers.EmployeeObserver;
import cafe.orders.Command;
import cafe.orders.DrinkOrder;
import cafe.orders.OrderCommand;
import cafe.orders.OrderSubject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ResourceLock(Resources.SYSTEM_OUT)
class DrinkOrderTests {

  private ByteArrayOutputStream output;
  private PrintStream originalOut;
  private PrintStream capturedOut;

  @BeforeEach
  void captureOutput() {
    originalOut = System.out;
    output = new ByteArrayOutputStream();
    capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8);
    System.setOut(capturedOut);
  }

  @AfterEach
  void restoreOutput() {
    System.setOut(originalOut);
    capturedOut.close();
  }

  @Test
  @DisplayName("New DrinkOrder should initially contain 0 drinks")
  void testNewOrderIsEmpty() {
    DrinkOrder order = new DrinkOrder();

    assertEquals(0, order.getCount());
  }

  @Test
  @DisplayName("add() should add drinks and ignore null values")
  void testAddIncreasesCountAndIgnoresNull() {
    DrinkOrder order = new DrinkOrder();

    order.add(new Coffee());
    order.add(null);
    order.add(new Tea());

    assertEquals(2, order.getCount());
  }

  @Test
  @DisplayName("remove() should remove the specified drink and ignore drinks not in the order")
  void testRemoveDecreasesCountAndSkipsRemovedDrink() {
    DrinkOrder order = new DrinkOrder();
    List<String> prepared = new ArrayList<>();
    PreparableDrink first = () -> prepared.add("first");
    PreparableDrink second = () -> prepared.add("second");
    PreparableDrink notAdded = () -> prepared.add("other");

    order.add(first);
    order.add(second);
    order.remove(notAdded);
    order.remove(null);
    assertEquals(2, order.getCount());

    order.remove(first);
    assertEquals(1, order.getCount());

    order.prepare();
    assertEquals(List.of("second"), prepared);
  }

  @Test
  @DisplayName("prepare() on an empty order should print 0 drinks and ready status")
  void testPrepareEmptyOrder() {
    DrinkOrder order = new DrinkOrder();

    order.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] The order has 0 drinks." + nl
        + "[APP] The order is ready." + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

  @Test
  @DisplayName("prepare() should prepare all drinks in the order sequentially")
  void testPrepareRunsAllDrinksInOrder() {
    DrinkOrder mobileOrder = new DrinkOrder();
    mobileOrder.add(new Coffee());
    mobileOrder.add(new Tea());

    mobileOrder.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] The order has 2 drinks." + nl
        + "[APP] Starting preparation: Coffee" + nl
        + "The water is boiling" + nl
        + "The coffee is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Coffee" + nl
        + "[APP] Starting preparation: Tea" + nl
        + "The water is boiling" + nl
        + "The tea is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Tea" + nl
        + "[APP] The order is ready." + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

  @Test
  @DisplayName("DrinkOrder should support nested DrinkOrder composites")
  void testNestedDrinkOrder() {
    DrinkOrder innerOrder = new DrinkOrder();
    innerOrder.add(new Coffee());

    DrinkOrder outerOrder = new DrinkOrder();
    outerOrder.add(innerOrder);
    outerOrder.add(new Tea());

    assertEquals(2, outerOrder.getCount());

    outerOrder.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] The order has 2 drinks." + nl
        + "[APP] The order has 1 drinks." + nl
        + "[APP] Starting preparation: Coffee" + nl
        + "The water is boiling" + nl
        + "The coffee is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Coffee" + nl
        + "[APP] The order is ready." + nl
        + "[APP] Starting preparation: Tea" + nl
        + "The water is boiling" + nl
        + "The tea is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Tea" + nl
        + "[APP] The order is ready." + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

  @Test
  @DisplayName("Mobile order flow with OrderCommand should notify observers and prepare all drinks")
  void testAssignmentMobileOrderFlow() {
    OrderSubject orderSubject = new OrderSubject();
    orderSubject.addObserver(new EmployeeObserver("Barista"));
    orderSubject.addObserver(new EmployeeObserver("Waiter"));

    DrinkOrder mobileOrder = new DrinkOrder();
    mobileOrder.add(new Coffee());
    mobileOrder.add(new Tea());

    Command mobileOrderCommand = new OrderCommand(orderSubject, "New mobile app order created");
    mobileOrderCommand.execute();
    mobileOrder.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "Barista notified: New mobile app order created" + nl
        + "Waiter notified: New mobile app order created" + nl
        + "[APP] The order has 2 drinks." + nl
        + "[APP] Starting preparation: Coffee" + nl
        + "The water is boiling" + nl
        + "The coffee is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Coffee" + nl
        + "[APP] Starting preparation: Tea" + nl
        + "The water is boiling" + nl
        + "The tea is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Tea" + nl
        + "[APP] The order is ready." + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

}
