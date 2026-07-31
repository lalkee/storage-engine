package com.milan.log;

import static com.milan.files.Page.INT_SIZE;

import java.util.Iterator;

import com.milan.files.Block;
import com.milan.files.Page;
import com.milan.interfaces.FileMgrInterface;

/**
 * provides ability to move through records of log file
 * in reverse order.
 */
public class LogIterator implements Iterator<LogRecordReader> {

  private Block block;
  private Page page;
  private int currRecord;

  public LogIterator(Block block, FileMgrInterface fileMgr) {
    this.block = block;
    this.page = new Page(fileMgr);
    page.read(block);
    currRecord = page.getInt(LogMgr.LAST_POS);
  }

  @Override
  public boolean hasNext() {
    return currRecord > 0 || block.getBlockNum() > 0;
  }

  @Override
  public LogRecordReader next() {
    if (currRecord == 0)
      moveToNextBlock();
    currRecord = page.getInt(currRecord);
    return new LogRecordReader(page, currRecord + INT_SIZE);
  }

  private void moveToNextBlock() {
    block = new Block(block.getFileName(), block.getBlockNum()-1);
    page.read(block);
    currRecord = page.getInt(LogMgr.LAST_POS);
  }
}
