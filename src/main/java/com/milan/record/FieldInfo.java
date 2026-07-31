package com.milan.record;

/**
 * type of field and its length in bytes.
 * types are represented using constants from java.sql.Types
 */
public class FieldInfo {
  private int type;
  private int length;

  public FieldInfo(int type, int length) {
    this.type = type;
    this.length = length;
  }

  public int getType() {
    return type;
  }

  public int getLength() {
    return length;
  }

}
