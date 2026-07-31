package com.milan.scan;

import com.milan.record.RecordId;
import com.milan.scan.constants.Constant;
import com.milan.scan.predicate.Predicate;

/**
 * returns only rows of underlying record that satisfy the predicate.
 * corresponds to WHERE sql clause.
 * all methods delegate to underlying scan, except
 * next() that checks if predicate is satisfied
 */
public class SelectScan implements UpdateScan {
  private Scan underlyingScan;
  private Predicate pred;

  public SelectScan(Scan scan, Predicate pred) {
    this.underlyingScan = scan;
    this.pred = pred;
  }

  @Override
  public void beforeFirst() {
    underlyingScan.beforeFirst();
  }

  @Override
  public boolean next() {
    while (underlyingScan.next()) {
      if (pred.isSatisfied(underlyingScan))
        return true;
    }
    return false;
  }

  @Override
  public void close() {
    underlyingScan.close();
  }

  @Override
  public Constant getVal(String fieldName) {
    return underlyingScan.getVal(fieldName);
  }

  @Override
  public int getInt(String fieldName) {
    return underlyingScan.getInt(fieldName);
  }

  @Override
  public String getString(String fieldName) {
    return underlyingScan.getString(fieldName);
  }

  @Override
  public boolean hasField(String fieldName) {
    return underlyingScan.hasField(fieldName);
  }

  // UpdateScan methods

  @Override
  public void setVal(String fieldName, Constant val) {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.setVal(fieldName, val);
  }

  @Override
  public void setInt(String fieldName, int val) {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.setInt(fieldName, val);
  }

  @Override
  public void setString(String fieldName, String val) {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.setString(fieldName, val);
  }

  @Override
  public void insert() {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.insert();
  }

  @Override
  public void delete() {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.delete();
  }

  @Override
  public RecordId getRid() {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    return updateScan.getRid();
  }

  @Override
  public void moveToRid(RecordId recordId) {
    UpdateScan updateScan = (UpdateScan) underlyingScan;
    updateScan.moveToRid(recordId);
  }
}
