package cafe.table;

import java.time.LocalTime;

public class CafeTable {

  private TableState state          = TableState.AVAILABLE;
  private LocalTime  lastChangeTime = LocalTime.now();

  public void reserve(LocalTime time) {
    updateState(time);
    this.state.reserve(this, time);
  }

  public void occupy() {
    occupy(LocalTime.now());
  }

  public void occupy(LocalTime time) {
    updateState(time);
    this.state.occupy(this, time);
  }

  public void release() {
    updateState(LocalTime.now());
    this.state.release(this);
  }

  public TableState getStatus() {
    return getStatus(LocalTime.now());
  }

  public TableState getStatus(LocalTime time) {
    updateState(time);
    return this.state;
  }

  void setState(TableState state, LocalTime time) {
    this.state = state;
    this.lastChangeTime = time;
  }

  LocalTime getLastChangeTime() {
    return this.lastChangeTime;
  }

  private void updateState(LocalTime time) {
    this.state.checkExpiration(this, time);
  }

}
