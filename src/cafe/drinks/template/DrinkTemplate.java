package cafe.drinks.template;

import cafe.drinks.PreparableDrink;

public abstract class DrinkTemplate implements PreparableDrink {

  protected String name;

  protected DrinkTemplate(String drinkName) {
    this.name = drinkName;
  }

  @Override
  public void prepare() {
    System.out.println("[APP] Starting preparation: " + this.name);
    boilWater();
    brew();
    pour();
    System.out.println("[APP] Done: " + name);

  }

  protected void boilWater() {
    System.out.println("The water is boiling");
  }

  protected abstract void brew();

  protected void pour() {
    System.out.println("The drink is pouring");
  }

}
