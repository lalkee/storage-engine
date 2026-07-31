package com.milan.record;

import java.util.HashMap;
import java.util.Map;

import com.milan.transaction.Transaction;

public class MetadataMgr {
  private TableInfo tableCatalogInfo, fieldCatalogInfo;
  public static final int MAX_NAME = 16;

  public MetadataMgr(Transaction tx) {
    Schema tableCatalogShema = new Schema();
    tableCatalogShema.addStringField("tbl_name", MAX_NAME);
    tableCatalogShema.addIntField("rec_len");
    tableCatalogInfo = new TableInfo("tbl_cat", tableCatalogShema);

    Schema fieldCatalogSchema = new Schema();
    fieldCatalogSchema.addStringField("tbl_name", MAX_NAME);
    fieldCatalogSchema.addStringField("fld_name", MAX_NAME);
    fieldCatalogSchema.addIntField("type");
    fieldCatalogSchema.addIntField("length");
    fieldCatalogSchema.addIntField("offset");
    fieldCatalogInfo = new TableInfo("fld_cat", fieldCatalogSchema);

    if (tx.size("tbl_cat.tbl") == 0)
      createTable("tbl_cat", tableCatalogShema, tx);

    if (tx.size("fld_cat.tbl") == 0)
      createTable("fld_cat", fieldCatalogSchema, tx);
  }

  private void createTable(String tableName, Schema schema, Transaction tx) {
    TableInfo tableInfo = new TableInfo(tableName, schema);
    RecordFile fieldCatalogFile = new RecordFile(fieldCatalogInfo, tx);
    for (String fieldName : schema.fields()) {
      fieldCatalogFile.insert();
      fieldCatalogFile.setString("tbl_name", tableName);
      fieldCatalogFile.setString("fld_name", fieldName);
      fieldCatalogFile.setInt("type", schema.type(fieldName));
      fieldCatalogFile.setInt("length", schema.length(fieldName));
      fieldCatalogFile.setInt("offset", tableInfo.offset(fieldName));
    }
    fieldCatalogFile.close();
  }

  public TableInfo getTableInfo(String tableName, Transaction tx) {
    RecordFile tableCatalogFile = new RecordFile(tableCatalogInfo, tx);
    int recordLen = -1;
    while (tableCatalogFile.next()) {
      if (tableCatalogFile.getString("tbl_name").equals(tableName)) {
        recordLen = tableCatalogFile.getInt("rec_len");
        break;
      }
    }
    tableCatalogFile.close();

    RecordFile fieldCatalogFile = new RecordFile(fieldCatalogInfo, tx);
    Schema schema = new Schema();
    Map<String, Integer> offsets = new HashMap<String, Integer>();
    while (fieldCatalogFile.next()) {
      if (fieldCatalogFile.getString("tbl_name").equals(tableName)) {
        String fieldName = fieldCatalogFile.getString("fld_name");
        int fieldType = fieldCatalogFile.getInt("type");
        int fieldLen = fieldCatalogFile.getInt("length");
        int offset = fieldCatalogFile.getInt("offset");
        offsets.put(fieldName, offset);
        schema.addField(fieldName, fieldType, fieldLen);
      }
    }
    fieldCatalogFile.close();
    return new TableInfo(tableName, schema, offsets, recordLen);
  }

}
