package cafe.drinks;

import cafe.drinks.template.DrinkTemplate;

public class Tea extends DrinkTemplate implements Drink {

  public Tea() {
    super("Tea");
  }

  @Override
  public String serve() {
    return "Tea";
  }

  @Override
  public void brew() {
    System.out.println("The tea is brewing");
  }

}
