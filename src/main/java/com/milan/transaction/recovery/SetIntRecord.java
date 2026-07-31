package com.milan.transaction.recovery;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.buffer.*;
import com.milan.files.Block;
import com.milan.log.LogRecordReader;

public class SetIntRecord implements LogRecord {
  private int txNum, offset, val;
  private Block block;

  public SetIntRecord(int txNum, Block block, int offset, int val) {
    this.txNum = txNum;
    this.block = block;
    this.offset = offset;
    this.val = val;
  }

  public SetIntRecord(LogRecordReader rec) {
    txNum = rec.nextInt();
    String filename = rec.nextString();
    int blockNum = rec.nextInt();
    block = new Block(filename, blockNum);
    offset = rec.nextInt();
    val = rec.nextInt();
  }

  @Override
  public int writeToLog(LogMgrInterface logMgr) {
    Object[] rec = new Object[] { LogRecordType.SETINT.getValue(), txNum, block.getFileName(),
        block.getBlockNum(), offset, val };
    return logMgr.append(rec);
  }

  @Override
  public LogRecordType type() {
    return LogRecordType.SETINT;
  }

  @Override
  public int getTxNumber() {
    return txNum;
  }

  public String toString() {
    return "<SETINT " + txNum + " " + block + " " + offset + " " + val + ">";
  }

  @Override
  public void undo(int txNum, BufferMgrInterface buffMgr) {
    Buffer buff = buffMgr.pin(block);
    buff.setInt(offset, val, txNum, -1);
    buffMgr.unpin(buff);
  }
}
