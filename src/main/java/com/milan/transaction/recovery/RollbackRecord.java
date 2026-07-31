package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.log.LogRecordReader;

public class RollbackRecord implements LogRecord {
  private int txnum;

  public RollbackRecord(int txnum) {
    this.txnum = txnum;
  }

  public RollbackRecord(LogRecordReader rec) {
    txnum = rec.nextInt();
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.ROLLBACK.getValue(), txnum };
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.ROLLBACK;
  }

  @Override
  public int getTxNumber() {
    return txnum;
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
  }

  @Override
  public String toString() {
    return "<ROLLBACK " + txnum + ">";
  }
}
