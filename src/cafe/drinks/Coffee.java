package cafe.drinks;

import cafe.drinks.template.DrinkTemplate;

public class Coffee extends DrinkTemplate implements Drink {

  public Coffee() {
    super("Coffee");
  }

  @Override
  public String serve() {
    return "Coffee";
  }

  @Override
  public void brew() {
    System.out.println("The coffee is brewing");
  }

}
