package com.milan.scan;

import java.util.Collection;

import com.milan.scan.constants.Constant;

/**
 * filters columns, corresponds to sql SELECT clause.
 * all methods delegate to underlying scan except
 * hasField() that filters columns
 */
public class ProjectScan implements Scan {
  private Scan underlyingScan;
  //fields to keep
  private Collection<String> fieldList;

  public ProjectScan(Scan s, Collection<String> fields) {
    this.underlyingScan = s;
    this.fieldList = fields;
  }

  @Override
  public void beforeFirst() {
    underlyingScan.beforeFirst();
  }

  @Override
  public boolean next() {
    return underlyingScan.next();
  }

  @Override
  public void close() {
    underlyingScan.close();
  }

  @Override
  public Constant getVal(String fieldName) {
    if (hasField(fieldName))
      return underlyingScan.getVal(fieldName);
    else
      throw new RuntimeException("field " + fieldName + " not found");
  }

  @Override
  public int getInt(String fieldName) {
    if (hasField(fieldName))
      return underlyingScan.getInt(fieldName);
    else
      throw new RuntimeException("field " + fieldName + " not found");
  }

  @Override
  public String getString(String fieldName) {
    if (hasField(fieldName))
      return underlyingScan.getString(fieldName);
    else
      throw new RuntimeException("field " + fieldName + " not found");
  }

  @Override
  public boolean hasField(String fieldName) {
    return fieldList.contains(fieldName);
  }

}
