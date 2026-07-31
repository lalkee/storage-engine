package com.milan.transaction.recovery;

import java.util.Iterator;
import com.milan.interfaces.LogMgrInterface;
import com.milan.log.LogRecordReader;

public class LogRecordIterator implements Iterator<LogRecord> {
  private Iterator<LogRecordReader> iterator;

  public LogRecordIterator(LogMgrInterface logMgr) {
    this.iterator = logMgr.getIterator();
  }

  public boolean hasNext() {
    return iterator.hasNext();
  }

  public LogRecord next() {
    LogRecordReader record = iterator.next();
    int op = record.nextInt();
    LogRecordType type = LogRecordType.fromInt(op);
    switch (type) {
      case CHECKPOINT:
        return new CheckpointRecord(record);
      case START:
        return new StartRecord(record);
      case COMMIT:
        return new CommitRecord(record);
      case ROLLBACK:
        return new RollbackRecord(record);
      case SETINT:
        return new SetIntRecord(record);
      case SETSTRING:
        return new SetStringRecord(record);
      default:
        return null;
    }
  }
}
