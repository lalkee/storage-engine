package com.milan.interfaces;

import com.milan.log.LogRecordReader;
import java.util.Iterator;

public interface LogMgrInterface {
    void flush(int lsn);
    Iterator<LogRecordReader> getIterator();
    int append(Object[] record);
}
