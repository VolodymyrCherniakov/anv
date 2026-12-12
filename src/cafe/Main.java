import java.time.LocalTime;

import cafe.drinks.Coffee;
import cafe.drinks.CustomDrink;
import cafe.drinks.Drink;
import cafe.drinks.Tea;
import cafe.drinks.config.CafeConfig;
import cafe.drinks.decorator.OwnMugDecorator;
import cafe.drinks.decorator.ToGoDecorator;
import cafe.drinks.factory.DrinkFactory;
import cafe.observers.EmployeeObserver;
import cafe.orders.Command;
import cafe.orders.DrinkOrder;
import cafe.orders.OrderCommand;
import cafe.orders.OrderSubject;
import cafe.payment.CardPayment;
import cafe.payment.CashPayment;
import cafe.payment.Checkout;
import cafe.payment.PaymentCommand;
import cafe.table.CafeTable;

void main() {
  // observer
  EmployeeObserver waiter = new EmployeeObserver("Waiter");

  OrderSubject order = new OrderSubject();
  order.addObserver(new EmployeeObserver("Barista"));
  order.addObserver(waiter);

  // factory
  System.out.println("Factory:");
  System.out.println(Drink.ORDER_PREFIX + " " + DrinkFactory.createDrink("tea").serve() + " in " + CafeConfig.getInstance().getCafeName());
  System.out.println(Drink.ORDER_PREFIX + " " + DrinkFactory.createDrink("coffee").serve() + " in " + CafeConfig.getInstance().getCafeName());

  // throwing exception
  //System.out.println(Drink.ORDER_PREFIX + " " + DrinkFactory.createDrink("beer").serve() + " in " + CafeConfig.getInstance().getCafeName());

  // builder
  System.out.println("\n\nBuilder:");
  CustomDrink customDrink = new CustomDrink.Builder("coffee").milk().sugar().build();
  String      msg         = customDrink + " in " + CafeConfig.getInstance().getCafeName();
  order.notifyAll(msg);

  // strategy
  OrderSubject payment = new OrderSubject();
  payment.addObserver(waiter);

  /*Checkout checkout = new Checkout(new CardPayment());
  payment.notifyAll(checkout.processPayment(150, 4));

  checkout.setStrategy(new CashPayment());
  payment.notifyAll(checkout.processPayment(300, 2));*/

  // command
  System.out.println("\n\nCommand:");
  CustomDrink coffee = new CustomDrink.Builder("coffee").milk().sugar().build();
  CustomDrink tea    = new CustomDrink.Builder("tea").sugar().build();

  String cafeName = CafeConfig.getInstance().getCafeName();

  Command coffeeOrder = new OrderCommand(order, coffee + " in " + cafeName);
  Command teaOrder    = new OrderCommand(order, tea + " in " + cafeName);
  coffeeOrder.execute();
  teaOrder.execute();

  Checkout checkout  = new Checkout(new CardPayment());
  Command  payByCard = new PaymentCommand(payment, checkout, 150, 4);
  payByCard.execute();

  checkout.setStrategy(new CashPayment());
  Command payByCash = new PaymentCommand(payment, checkout, 100, 2);
  payByCash.execute();

  //decorator
  System.out.println("\n\nDecorator:");
  CustomDrink coffeeOwnMugToGo = new
    CustomDrink.Builder("coffee").milk().sugar().build();
  coffeeOwnMugToGo = new OwnMugDecorator(new ToGoDecorator(coffeeOwnMugToGo));

  CustomDrink teaOwnMug = new CustomDrink.Builder("tea").sugar().build();
  teaOwnMug = new OwnMugDecorator(teaOwnMug);

  new OrderCommand(order, coffeeOwnMugToGo + " in " + cafeName).execute();
  new OrderCommand(order, teaOwnMug + " in " + cafeName).execute();

  // STATE - CafeTable
  System.out.println("\n\nState:");

  CafeTable table1 = new CafeTable();
  // Rezervace stolu v 10:00
  table1.reserve(LocalTime.of(10, 0));
  // Po pěti minutách je stůl stále rezervovaný
  System.out.println(table1.getStatus(LocalTime.of(10, 5)));
  // RESERVED
  // Po deseti minutách rezervace vyprší
  System.out.println(table1.getStatus(LocalTime.of(10, 10)));
  // AVAILABLE
  // Obsazení stolu ve 12:00
  table1.occupy(LocalTime.of(12, 0));
  // Po hodině a půl je stůl stále obsazený
  System.out.println(table1.getStatus(LocalTime.of(13, 30)));
  // OCCUPIED
  // Po dvou hodinách se stůl automaticky uvolní
  System.out.println(table1.getStatus(LocalTime.of(14, 0)));
  // AVAILABLE
  // Obsazení s využitím aktuálního systémového času
  table1.occupy();
  System.out.println(table1.getStatus());
  // OCCUPIED

  // TEMPLATE AND COMPOSITE
  System.out.println("\n\nTemplate and Composite:");
  DrinkOrder mobileOrder = new DrinkOrder();
  mobileOrder.add(new Coffee());
  mobileOrder.add(new Tea());
  Command mobileOrderCommand = new OrderCommand(
    order,
    "New mobile app order created"
  );
  mobileOrderCommand.execute();
  mobileOrder.prepare();
}
