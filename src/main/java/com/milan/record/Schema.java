package com.milan.record;
import static java.sql.Types.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

//record layout of a table, contains map of field names and their metadata (type and length)
public class Schema {
  private Map<String, FieldInfo> info = new HashMap<>();

  public Schema() {
  }

  public void addField(String fieldName, int type, int length) {
    info.put(fieldName, new FieldInfo(type, length));
  }

  public void addIntField(String fieldName) {
    addField(fieldName, INTEGER, 0);
  }

  public void addStringField(String fieldName, int length) {
    addField(fieldName, VARCHAR, length);
  }

  public void add(String fieldName, Schema schema) {
    addField(fieldName, schema.type(fieldName), schema.length(fieldName));
  }

  public Collection<String> fields() {
    return info.keySet();
  }

  public boolean hasField(String fieldName) {
    return fields().contains(fieldName);
  }

  public int length(String fieldName) {
    return info.get(fieldName).getLength();
  }

  public int type(String fieldName) {
    return info.get(fieldName).getType();
  }
}
