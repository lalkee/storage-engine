package com.milan.scan;

import com.milan.scan.constants.Constant;

/**
 * cartesian product of two scans,
 * corresponds to CROSS JOIN
 */
public class ProductScan implements Scan {
  private Scan scan1, scan2;

  public ProductScan(Scan scan1, Scan scan2) {
    this.scan1 = scan1;
    this.scan2 = scan2;
    scan1.next();
  }

  @Override
  public void beforeFirst() {
    scan1.beforeFirst();
    scan1.next();
    scan2.beforeFirst();
  }

  @Override
  public boolean next() {
    if (scan2.next())
      return true;
    else {
      scan2.beforeFirst();
      return scan2.next() && scan1.next();
    }
  }

  @Override
  public void close() {
    scan1.close();
    scan2.close();
  }

  @Override
  public Constant getVal(String fieldName) {
    if (scan1.hasField(fieldName))
      return scan1.getVal(fieldName);
    else
      return scan2.getVal(fieldName);
  }

  @Override
  public int getInt(String fieldName) {
    if (scan1.hasField(fieldName))
      return scan1.getInt(fieldName);
    else
      return scan2.getInt(fieldName);

  }

  @Override
  public String getString(String fieldName) {
    if (scan1.hasField(fieldName))
      return scan1.getString(fieldName);
    else
      return scan2.getString(fieldName);
  }

  @Override
  public boolean hasField(String fieldName) {
    return scan1.hasField(fieldName) || scan2.hasField(fieldName);
  }

}
