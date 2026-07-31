package com.milan.scan;

import com.milan.record.RecordId;
import com.milan.scan.constants.Constant;

/**
 * interface for scans that can be updatable.
 * not all scans can be updated, for example data
 * in product and project scans cannot be directly
 * mapped to single record in real tables.
 */
public interface UpdateScan extends Scan {

  void setVal(String fieldName, Constant val);

  void setInt(String fieldName, int val);

  void setString(String fieldName, String val);

  void insert();

  /**
   * delete current record
   */
  void delete();

  RecordId getRid();

  void moveToRid(RecordId recordId);
}
