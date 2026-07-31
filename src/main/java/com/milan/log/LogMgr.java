package com.milan.log;

import static com.milan.files.Page.BLOCK_SIZE;
import static com.milan.files.Page.INT_SIZE;
import static com.milan.files.Page.STR_SIZE;

import java.util.Iterator;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.files.Block;
import com.milan.files.Page;

//responsible for writing log records to the log file
public class LogMgr implements LogMgrInterface {
  /**
   * this constant is offset at which the integer denoting
   * the newest record in specific block is located.
   * currently, such integer is always located in the
   * beginning of the block.
   */
  public static final int LAST_POS = 0;

  private String logFile;
  private Page page;
  private Block currBlock;
  private int currPos;

  private FileMgrInterface fileMgr;

  public LogMgr(String logFile, FileMgrInterface fileMgr) {
    this.logFile = logFile;
    this.fileMgr = fileMgr;
    this.page = new Page(fileMgr);
    int logSize = fileMgr.blockCount(logFile);
    if (logSize == 0)
      appendNewBlock();
    else {
      currBlock = new Block(logFile, logSize - 1);
      page.read(currBlock);
      currPos = getLastRecordPosition() + INT_SIZE;
    }
  }

  /**
   * flushes only if block with requested log sequence number
   * has not already been written to disk
   */
  public void flush(int lsn) {
    if (lsn >= currentLsn())
      flush();
  }

  //writes current buffered block of records to disk
  private void flush() {
    page.write(currBlock);
  }

  public synchronized Iterator<LogRecordReader> getIterator() {
    flush();
    return new LogIterator(currBlock, fileMgr);
  }

  /**
   * appends a log record to the file.
   * the record is an array of integers and strings.
   */
  public synchronized int append(Object[] record) {
    int recordSize = INT_SIZE;
    for (Object obj : record)
      recordSize += size(obj);
    if (currPos + recordSize >= BLOCK_SIZE) {
      flush();
      appendNewBlock();
    }
    for (Object obj : record)
      appendVal(obj);
    finalizeRecord();
    return currentLsn();
  }

  /**
   * completes creation of log record by
   * linking it to the record that came before it
   */
  private void finalizeRecord() {
    page.setInt(currPos, getLastRecordPosition());
    setLastRecordPosition(currPos);
    currPos += INT_SIZE;
  }

  private void appendVal(Object val) {
    if (val instanceof String)
      page.setString(currPos, (String) val);
    else
      page.setInt(currPos, (Integer) val);
    currPos += size(val);
  }

  private int size(Object val) {
    if (val instanceof String) {
      String sval = (String) val;
      return STR_SIZE(sval.length());
    } else
      return INT_SIZE;
  }


  private int currentLsn() {
    return currBlock.getBlockNum();
  }

  private int getLastRecordPosition() {
    return page.getInt(LAST_POS);
  }

  private void appendNewBlock() {
    setLastRecordPosition(0);
    currPos = INT_SIZE;
    currBlock = page.append(logFile);
  }

  private void setLastRecordPosition(int pos) {
    page.setInt(LAST_POS, pos);
  }

}
