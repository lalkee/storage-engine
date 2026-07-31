package com.milan.scan;

import com.milan.scan.constants.Constant;

/**
 * abstraction used for traversing and reading data.
 * there is a scan class for each relational algebra operator
 * supported by this database engine (select, where, join)
 */
public interface Scan {
  //positions scan before its first record
  void beforeFirst();

  boolean next();

  void close();

  /**
   * returns value of specified field in form of
   * constant, so it can be compared with other constants
   */
  Constant getVal(String fieldName);

  int getInt(String fieldName);

  String getString(String fieldName);

  boolean hasField(String fieldName);
}
