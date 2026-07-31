package com.milan.scan;

import com.milan.interfaces.RecordFileInterface;
import com.milan.record.RecordId;
import com.milan.record.Schema;
import com.milan.record.TableInfo;
import com.milan.scan.constants.Constant;
import com.milan.scan.constants.IntConstant;
import com.milan.scan.constants.StringConstant;
import static java.sql.Types.INTEGER;

//a scan corresponding to a whole table.
public class TableScan implements UpdateScan{
  private RecordFileInterface recordFile;
  private Schema schema;

  public TableScan(TableInfo tableInfo, RecordFileInterface recordFile) {
    this.recordFile = recordFile;
    schema = tableInfo.getSchema();
  }

  public void beforeFirst() {
    recordFile.beforeFirst();
  }

  public boolean next() {
    return recordFile.next();
  }

  public void close() {
    recordFile.close();
  }

  public Constant getVal(String fieldName) {
    if (schema.type(fieldName) == INTEGER)
      return new IntConstant(recordFile.getInt(fieldName));
    else
      return new StringConstant(recordFile.getString(fieldName));
  }

  public int getInt(String fieldName) {
    return recordFile.getInt(fieldName);
  }

  public String getString(String fieldName) {
    return recordFile.getString(fieldName);
  }

  public boolean hasField(String fieldName) {
    return schema.hasField(fieldName);
  }

  // UpdateScan methods

  @Override
  public void setVal(String fieldName, Constant val) {
    if (schema.type(fieldName) == INTEGER) {
      recordFile.setInt(fieldName, (Integer) val.asJavaVal());
    }  else {
      recordFile.setString(fieldName, (String) val.asJavaVal());
    }
  }

  public void setInt(String fieldName, int val) {
    recordFile.setInt(fieldName, val);
  }

  public void setString(String fieldName, String val) {
    recordFile.setString(fieldName, val);
  }

  public void delete() {
    recordFile.delete();
  }

  public void insert() {
    recordFile.insert();
  }

  public RecordId getRid() {
    return recordFile.currRecordId();
  }

  public void moveToRid(RecordId rid) {
    recordFile.moveToRid(rid);
  }

}
