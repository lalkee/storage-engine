package com.milan.transaction;

import com.milan.buffer.Buffer;
import com.milan.buffer.PageFormatter;
import com.milan.files.Block;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.interfaces.ConcurrencyMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.interfaces.RecoveryMgrInterface;

/**
 * transaction management ensuring ACID properties
 */
public class Transaction {
  private static int nextTxNum = 0;
  private static final int END_OF_FILE = -1;
  private RecoveryMgrInterface recoveryMgr;
  private ConcurrencyMgrInterface concurMgr;
  private BufferMgrInterface bufferMgr;
  private FileMgrInterface fileMgr;
  private BufferList bufferList;
  private int txNum;

  public Transaction(RecoveryMgrInterface recoveryMgr, ConcurrencyMgrInterface concurMgr, BufferMgrInterface bufferMgr, FileMgrInterface fileMgr) {
    this.txNum = nextTxNumber();
    this.recoveryMgr = recoveryMgr;
    this.concurMgr = concurMgr;
    this.bufferMgr = bufferMgr;
    this.fileMgr = fileMgr;
    this.bufferList = new BufferList(bufferMgr);
  }

  /**
   * commits current transaction.
   * recovery manager flushes all modified buffers and corresponding
   * log records, as well as commit record.
   * after that transaction releases all pins and locks.
   */
  public void commit() {
    recoveryMgr.commit();
    concurMgr.release();
    bufferList.unpinAll();
    System.out.println("transaction " + txNum + " committed");
  }

  public void rollback() {
    recoveryMgr.rollback();
    concurMgr.release();
    bufferList.unpinAll();
    System.out.println("transaction " + txNum + " rolled back");
  }

  public void recover() {
    bufferMgr.flushAll(txNum);
    recoveryMgr.recover();
  }

  public void pin(Block block) {
    bufferList.pin(block);
  }

  public void unpin(Block block) {
    bufferList.unpin(block);
  }

  public int getInt(Block block, int offset) {
    concurMgr.sLock(block);
    Buffer buff = bufferList.getBuffer(block);
    return buff.getInt(offset);
  }

  public String getString(Block block, int offset) {
    concurMgr.sLock(block);
    Buffer buff = bufferList.getBuffer(block);
    return buff.getString(offset);
  }

  public void setInt(Block block, int offset, int val) {
    concurMgr.xLock(block);
    Buffer buff = bufferList.getBuffer(block);
    int lsn = recoveryMgr.setInt(buff, offset, val);
    buff.setInt(offset, val, txNum, lsn);
  }

  public void setString(Block block, int offset, String val) {
    concurMgr.xLock(block);
    Buffer buff = bufferList.getBuffer(block);
    int lsn = recoveryMgr.setString(buff, offset, val);
    buff.setString(offset, val, txNum, lsn);
  }

  public int size(String filename) {
    /**
     * concurrency manager locks single blocks,
     * that's why dummy block is used to control
     * synchronize operations on file structure such as size() and append().
     * for example, calling size() before appending new block to file
     * is finished would return stale value
     */
    Block eofBlock = new Block(filename, END_OF_FILE);
    concurMgr.sLock(eofBlock);
    return fileMgr.blockCount(filename);
  }

  public Block append(String filename, PageFormatter fmtr) {
    Block eofBlock = new Block(filename, END_OF_FILE);
    concurMgr.xLock(eofBlock);
    Block block = bufferList.pinNew(filename, fmtr);
    unpin(block);
    return block;
  }

  private static synchronized int nextTxNumber() {
    nextTxNum++;
    System.out.println("new transaction: " + nextTxNum);
    return nextTxNum;
  }
}
