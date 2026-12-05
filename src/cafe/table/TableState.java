package cafe.table;

import java.time.LocalTime;

public enum TableState {
  AVAILABLE {
    @Override
    public void reserve(CafeTable table, LocalTime time) {
      table.setState(RESERVED, time);
    }

    @Override
    public void occupy(CafeTable table, LocalTime time) {
      table.setState(OCCUPIED, time);
    }

    @Override
    public void release(CafeTable table) {
      throw new IllegalStateException("Table is already available.");
    }

    @Override
    public void checkExpiration(CafeTable table, LocalTime time) {
      // Available tables do not expire.
    }
  },
  RESERVED {
    @Override
    public void reserve(CafeTable table, LocalTime time) {
      throw new IllegalStateException("Table is already reserved.");
    }

    @Override
    public void occupy(CafeTable table, LocalTime time) {
      table.setState(OCCUPIED, time);
    }

    @Override
    public void release(CafeTable table) {
      table.setState(AVAILABLE, LocalTime.now());
    }

    @Override
    public void checkExpiration(CafeTable table, LocalTime time) {
      if (!time.isBefore(table.getLastChangeTime().plusMinutes(10))) {
        table.setState(AVAILABLE, time);
      }
    }
  },
  OCCUPIED {
    @Override
    public void reserve(CafeTable table, LocalTime time) {
      throw new IllegalStateException("Table is already occupied.");
    }

    @Override
    public void occupy(CafeTable table, LocalTime time) {
      throw new IllegalStateException("Table is already occupied.");
    }

    @Override
    public void release(CafeTable table) {
      table.setState(AVAILABLE, LocalTime.now());
    }

    @Override
    public void checkExpiration(CafeTable table, LocalTime time) {
      if (!time.isBefore(table.getLastChangeTime().plusHours(2))) {
        table.setState(AVAILABLE, time);
      }
    }
  };

  public abstract void reserve(CafeTable table, LocalTime time);

  public abstract void occupy(CafeTable table, LocalTime time);

  public abstract void release(CafeTable table);

  public abstract void checkExpiration(CafeTable table, LocalTime time);
}
