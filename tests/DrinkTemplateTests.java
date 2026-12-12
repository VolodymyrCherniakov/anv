import cafe.drinks.Coffee;
import cafe.drinks.PreparableDrink;
import cafe.drinks.Tea;
import cafe.drinks.template.DrinkTemplate;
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
class DrinkTemplateTests {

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
  @DisplayName("prepare() should invoke boilWater(), brew(), and pour() in exact order")
  void testTemplateExecutesStepsInOrder() {
    List<String> steps = new ArrayList<>();
    DrinkTemplate drink = new DrinkTemplate("TestDrink") {
      @Override
      public void boilWater() {
        steps.add("boilWater");
      }

      @Override
      protected void brew() {
        steps.add("brew");
      }

      @Override
      public void pour() {
        steps.add("pour");
      }
    };

    drink.prepare();

    assertEquals(List.of("boilWater", "brew", "pour"), steps);
  }

  @Test
  @DisplayName("Custom DrinkTemplate subclass should print start, default steps, custom brew, and done")
  void testCustomTemplateOutputsAllSteps() {
    DrinkTemplate hotChocolate = new DrinkTemplate("Hot Chocolate") {
      @Override
      protected void brew() {
        System.out.println("Mixing cocoa powder");
      }
    };

    hotChocolate.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] Starting preparation: Hot Chocolate" + nl
        + "The water is boiling" + nl
        + "Mixing cocoa powder" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Hot Chocolate" + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

  @Test
  @DisplayName("Coffee.prepare() should print the full coffee preparation sequence")
  void testCoffeePrepareOutput() {
    PreparableDrink coffee = new Coffee();

    coffee.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] Starting preparation: Coffee" + nl
        + "The water is boiling" + nl
        + "The coffee is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Coffee" + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

  @Test
  @DisplayName("Tea.prepare() should print the full tea preparation sequence")
  void testTeaPrepareOutput() {
    PreparableDrink tea = new Tea();

    tea.prepare();

    String nl = System.lineSeparator();
    assertEquals(
      "[APP] Starting preparation: Tea" + nl
        + "The water is boiling" + nl
        + "The tea is brewing" + nl
        + "The drink is pouring" + nl
        + "[APP] Done: Tea" + nl,
      output.toString(StandardCharsets.UTF_8)
    );
  }

}
