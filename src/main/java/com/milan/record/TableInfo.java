package com.milan.record;

import static com.milan.files.Page.INT_SIZE;
import static com.milan.files.Page.STR_SIZE;
import static java.sql.Types.INTEGER;

import java.util.HashMap;
import java.util.Map;

/**
 * metadata of table and its records (rows).
 * one table = one file
 */
public class TableInfo {
  private Schema schema;
  //field names and their physical offsets in bytes
  private Map<String, Integer> offsets;
  //size of single record (row) in bytes
  private int recordLen;
  private String tableName;

  public TableInfo(String tableName, Schema schema) {
    this.tableName = tableName;
    this.schema = schema;
    offsets = new HashMap<>();
    int position = 0;
    for (String fieldName : schema.fields()) {
      offsets.put(fieldName, position);
      position += lengthInBytes(fieldName);
    }
    recordLen = position;
  }

  public TableInfo(String tableName, Schema schema, Map<String, Integer> offsets, int recordLen) {
    this.tableName = tableName;
    this.schema = schema;
    this.offsets = offsets;
    this.recordLen = recordLen;
  }

  public String fileName() {
    return tableName + ".tbl";
  }

  public Schema getSchema() {
    return schema;
  }

  public int offset(String fieldName) {
    return offsets.get(fieldName);
  }

  public int getRecordLen() {
    return recordLen;
  }

  private int lengthInBytes(String fieldName) {
    int fieldType = schema.type(fieldName);
    if (fieldType == INTEGER)
      return INT_SIZE;
    else
      return STR_SIZE(schema.length(fieldName));
  }

}
