package com.milan.buffer;

import com.milan.files.Block;

import com.milan.interfaces.BufferMgrInterface;
import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.FileMgrInterface;

//wrapper for buffer pool providing synchronization
public class BufferMgr implements BufferMgrInterface {
  private static final long MAX_TIME = 10000;
  private BufferPool bufferPool;

  public BufferMgr(int numBuffers, LogMgrInterface logMgr, FileMgrInterface fileMgr) {
    bufferPool = new BufferPool(numBuffers, logMgr, fileMgr);
  }

  public synchronized Buffer pin(Block block) {
    try {
      long timestamp = System.currentTimeMillis();
      Buffer buffer = bufferPool.pin(block);
      while (buffer == null && !waitingTooLong(timestamp)) {
        wait(MAX_TIME);
        buffer = bufferPool.pin(block);
      }
      if (buffer == null)
        throw new BufferAbortException();
      return buffer;
    } catch (InterruptedException e) {
      throw new BufferAbortException();
    }
  }

  public synchronized Buffer pinNew(String filename, PageFormatter fmtr) {
    try {
      long timestamp = System.currentTimeMillis();
      Buffer buffer = bufferPool.pinNew(filename, fmtr);
      while (buffer == null && !waitingTooLong(timestamp)) {
        wait(MAX_TIME);
        buffer = bufferPool.pinNew(filename, fmtr);
      }
      if (buffer == null)
        throw new BufferAbortException();
      return buffer;
    } catch (InterruptedException e) {
      throw new BufferAbortException();
    }
  }

  public synchronized void unpin(Buffer buffer) {
    bufferPool.unpin(buffer);
    if (!buffer.isPinned())
      notifyAll();
  }

  public void flushAll(int txNum) {
    bufferPool.flushAll(txNum);
  }

  public int available() {
    return bufferPool.available();
  }

  private boolean waitingTooLong(long startTime) {
    return System.currentTimeMillis() - startTime > MAX_TIME;
  }
}
