package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;

public interface LogRecord {
  // returns lsn
  int writeToLog(LogMgrInterface logMgr);

  LogRecordType type();

  // returns transaction id
  int getTxNumber();

  void undo(int txNum, BufferMgrInterface bufferMgr);
}
