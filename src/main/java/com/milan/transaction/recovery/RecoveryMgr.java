package com.milan.transaction.recovery;

import com.milan.files.Block;
import com.milan.buffer.Buffer;
import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import java.util.*;

// each transaction has its own recovery manager.
import com.milan.interfaces.RecoveryMgrInterface;

//each transaction has its own recovery manager
public class RecoveryMgr implements RecoveryMgrInterface {
  private int txNum;
  private LogMgrInterface logMgr;
  private BufferMgrInterface buffMgr;

  public RecoveryMgr(int txNum, LogMgrInterface logMgr, BufferMgrInterface buffMgr) {
    this.txNum = txNum;
    this.logMgr = logMgr;
    this.buffMgr = buffMgr;
    new StartRecord(txNum).writeToLog(logMgr);
  }

  /**
   *
   */
  public void commit() {
    buffMgr.flushAll(txNum);
    int lsn = new CommitRecord(txNum).writeToLog(logMgr);
    logMgr.flush(lsn);
  }

  public void rollback() {
    doRollback();
    buffMgr.flushAll(txNum);
    int lsn = new RollbackRecord(txNum).writeToLog(logMgr);
    logMgr.flush(lsn);
  }

  public void recover() {
    doRecover();
    buffMgr.flushAll(txNum);
    int lsn = new CheckpointRecord().writeToLog(logMgr);
    logMgr.flush(lsn);
  }

  public int setInt(Buffer buff, int offset, int newVal) {
    int oldVal = buff.getInt(offset);
    Block blk = buff.block();
    return new SetIntRecord(txNum, blk, offset, oldVal).writeToLog(logMgr);
  }

  public int setString(Buffer buff, int offset, String newVal) {
    String oldVal = buff.getString(offset);
    Block blk = buff.block();
    return new SetStringRecord(txNum, blk, offset, oldVal).writeToLog(logMgr);
  }

  private void doRollback() {
    Iterator<LogRecord> iter = new LogRecordIterator(logMgr);
    while (iter.hasNext()) {
      LogRecord rec = iter.next();
      if (rec.getTxNumber() == txNum) {
        if (rec.type() == LogRecordType.START)
          return;
        rec.undo(txNum, buffMgr);
      }
    }
  }

  /**
   * undo-only recovery. if there are records belonging
   * to a transaction, but no commit record for that transaction,
   * all other records will be undone
   */
  private void doRecover() {
    Collection<Integer> finishedTxs = new ArrayList<>();
    Iterator<LogRecord> iter = new LogRecordIterator(logMgr);
    while (iter.hasNext()) {
      LogRecord rec = iter.next();
      if (rec.type() == LogRecordType.CHECKPOINT)
        return;
      if (rec.type() == LogRecordType.COMMIT || rec.type() == LogRecordType.ROLLBACK)
        finishedTxs.add(rec.getTxNumber());
      else if (!finishedTxs.contains(rec.getTxNumber()))
        rec.undo(rec.getTxNumber(), buffMgr);
    }
  }

}
