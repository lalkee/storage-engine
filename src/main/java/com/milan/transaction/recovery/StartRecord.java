package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.log.LogRecordReader;

public class StartRecord implements LogRecord {
  private int txNum;

  public StartRecord(int txNum) {
    this.txNum = txNum;
  }

  public StartRecord(LogRecordReader rec) {
    txNum = rec.nextInt();
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.START.getValue(), txNum };
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.START;
  }

  @Override
  public int getTxNumber() {
    return txNum;
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
  }

  @Override
  public String toString() {
    return "<START " + txNum + ">";
  }
}
