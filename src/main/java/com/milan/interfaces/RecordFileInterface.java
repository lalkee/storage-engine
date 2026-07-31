package com.milan.interfaces;

import com.milan.record.RecordId;

public interface RecordFileInterface {
    void close();
    void beforeFirst();
    boolean next();
    int getInt(String fieldName);
    String getString(String fieldName);
    void setInt(String fieldName, int val);
    void setString(String fieldName, String val);
    void delete();
    void insert();
    RecordId currRecordId();
    void moveToRid(RecordId recordId);
}
