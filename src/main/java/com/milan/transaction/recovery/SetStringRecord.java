package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.buffer.*;
import com.milan.files.Block;
import com.milan.log.LogRecordReader;

public class SetStringRecord implements LogRecord {
  private int txNum, offset;
  private String val;
  private Block block;

  public SetStringRecord(int txNum, Block block, int offset, String val) {
    this.txNum = txNum;
    this.block = block;
    this.offset = offset;
    this.val = val;
  }

  public SetStringRecord(LogRecordReader rec) {
    txNum = rec.nextInt();
    String filename = rec.nextString();
    int blockNum = rec.nextInt();
    block = new Block(filename, blockNum);
    offset = rec.nextInt();
    val = rec.nextString();
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.SETSTRING.getValue(), txNum, block.getFileName(),
        block.getBlockNum(), offset, val };
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.SETSTRING;
  }

  @Override
  public int getTxNumber() {
    return txNum;
  }

  @Override
  public String toString() {
    return "<SETSTRING " + txNum + " " + block + " " + offset + " " + val + ">";
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
    Buffer buff = buffMgr.pin(block);
    buff.setString(offset, val, txNum, -1);
    buffMgr.unpin(buff);
  }
}
