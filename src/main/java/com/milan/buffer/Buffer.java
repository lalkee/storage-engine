package com.milan.buffer;

import com.milan.files.Block;
import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.PageInterface;

/**
 * buffer object wraps single page and stores additional information
 * needed for buffer management, such as
 */
public class Buffer {
  private PageInterface contents;
  private LogMgrInterface logMgr;
  private Block block = null;
  private int pins = 0;
  private int modifiedBy = -1;
  private int logSequenceNumber = -1;

  public Buffer(PageInterface contents, LogMgrInterface logMgr) {
    this.contents = contents;
    this.logMgr = logMgr;
  }

  public int getInt(int offset) {
    return contents.getInt(offset);
  }

  public String getString(int offset) {
    return contents.getString(offset);
  }

  /**
   * methods for writing integer and string.
   * it is assumed that the transaction has already written
   * appropriate log record.
   * they save transaction numbers and lsn, except in case
   * lsn is -1 meaning log record was not necessary
   */

  public void setInt(int offset, int val, int txnum, int lsn) {
    modifiedBy = txnum;
    if (lsn >= 0)
      logSequenceNumber = lsn;
    contents.setInt(offset, val);
  }

  public void setString(int offset, String val, int txnum, int lsn) {
    modifiedBy = txnum;
    if (lsn >= 0)
      logSequenceNumber = lsn;
    contents.setString(offset, val);
  }

  public Block block() {
    return block;
  }

  /**
   * writes the corresponding log record and the
   * page itself to the disk only if page was modified
   */
  void flush() {
    if (modifiedBy >= 0) {
      logMgr.flush(logSequenceNumber);
      contents.write(block);
      modifiedBy = -1;
    }
  }

  void pin() {
    pins++;
  }

  void unpin() {
    pins--;
  }

  boolean isPinned() {
    return pins > 0;
  }

  boolean isModifiedBy(int txnum) {
    return txnum == modifiedBy;
  }

  /**
   * reads contents of block to buffer. if old contents was modified,
   * it saves it flushes it to disk first
   */
  void assignToBlock(Block b) {
    flush();
    block = b;
    contents.read(block);
    pins = 0;
  }

  /**
   * assigns new empty page to the buffer.
   * page needs to be formated so it really represents clean slate
   * and not some leftover bytes
   */
  void assignToNew(String filename, PageFormatter fmtr) {
    flush();
    fmtr.format(contents);
    block = contents.append(filename);
    pins = 0;
  }
}
