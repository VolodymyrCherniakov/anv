package cafe.orders;

import cafe.drinks.PreparableDrink;

import java.util.ArrayList;

public class DrinkOrder implements PreparableDrink {

  private ArrayList<PreparableDrink> drinks = new ArrayList<PreparableDrink>();

  public void add(PreparableDrink drink) {
    if (drink != null) {
      this.drinks.add(drink);
    }
  }

  public void remove(PreparableDrink drink) {
    this.drinks.remove(drink);
  }

  public int getCount() {
    return drinks.size();
  }

  @Override
  public void prepare() {
    System.out.println("[APP] The order has " + getCount() + " drinks.");
    for (int i = 0; i < getCount(); i++) {
      this.drinks.get(i).prepare();
    }
    System.out.println("[APP] The order is ready.");
  }

}
