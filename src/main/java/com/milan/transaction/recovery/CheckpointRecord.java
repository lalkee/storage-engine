package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.log.LogRecordReader;

public class CheckpointRecord implements LogRecord {

  public CheckpointRecord() {
  }

  public CheckpointRecord(LogRecordReader rec) {
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.CHECKPOINT.getValue() };
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.CHECKPOINT;
  }

  @Override
  public int getTxNumber() {
    return -1;
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
  }

  @Override
  public String toString() {
    return "<CHECKPOINT>";
  }
}
