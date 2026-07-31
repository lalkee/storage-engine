package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.log.LogRecordReader;

public class CommitRecord implements LogRecord {
  private int txNum;

  public CommitRecord(int txNum) {
    this.txNum = txNum;
  }

  public CommitRecord(LogRecordReader rec) {
    txNum = rec.nextInt();
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.COMMIT.getValue(), txNum};
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.COMMIT;
  }

  @Override
  public int getTxNumber() {
    return txNum;
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
  }

  public String toString() {
    return "<COMMIT " + txNum + ">";
  }
}
