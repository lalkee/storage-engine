package com.milan.buffer;

import com.milan.files.Block;

import com.milan.interfaces.LogMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.files.Page;

//manages the pinning and unpinning of buffers to blocks
public class BufferPool {
  private Buffer[] bufferPool;
  private int numAvailable;

  public BufferPool(int numBuffers, LogMgrInterface logMgr, FileMgrInterface fileMgr) {
    bufferPool = new Buffer[numBuffers];
    numAvailable = numBuffers;
    for (int i = 0; i < numBuffers; i++)
      bufferPool[i] = new Buffer(new Page(fileMgr), logMgr);
  }

  //flushes dirty buffers modified by specific transaction
  synchronized void flushAll(int txNum) {
    for (Buffer buffer : bufferPool)
      if (buffer.isModifiedBy(txNum))
        buffer.flush();
  }

  synchronized Buffer pin(Block block) {
    Buffer buffer = findExistingBuffer(block);
    if (buffer == null) {
      buffer = chooseUnpinnedBuffer();
      if (buffer == null)
        return null;
      buffer.assignToBlock(block);
    }
    if (!buffer.isPinned())
      numAvailable--;
    buffer.pin();
    return buffer;
  }

  synchronized Buffer pinNew(String filename, PageFormatter fmtr) {
    Buffer buff = chooseUnpinnedBuffer();
    if (buff == null)
      return null;
    buff.assignToNew(filename, fmtr);
    numAvailable--;
    buff.pin();
    return buff;
  }

  synchronized void unpin(Buffer buffer) {
    buffer.unpin();
    if (!buffer.isPinned())
      numAvailable++;
  }

  int available() {
    return numAvailable;
  }

  private Buffer chooseUnpinnedBuffer() {
    for (Buffer buffer : bufferPool) {
      if (!buffer.isPinned())
        return buffer;
    }
    return null;
  }

  private Buffer findExistingBuffer(Block block) {
    for (Buffer buffer : bufferPool) {
      Block existingBlock = buffer.block();
      if (existingBlock != null && existingBlock.equals(block))
        return buffer;
    }
    return null;
  }
}
