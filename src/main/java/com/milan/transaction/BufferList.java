package com.milan.transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.milan.interfaces.BufferMgrInterface;
import com.milan.buffer.Buffer;
import com.milan.buffer.PageFormatter;
import com.milan.files.Block;

/**
 * each transaction has its own buffer list
 * that manages buffers that are currently pinned by it
 */
public class BufferList {
  private Map<Block, Buffer> buffers = new HashMap<Block, Buffer>();
  private List<Block> pins = new ArrayList<Block>();
  private BufferMgrInterface bufferMgr;

  public BufferList(BufferMgrInterface bufferMgr) {
    this.bufferMgr = bufferMgr;
  }

  Buffer getBuffer(Block block) {
    return buffers.get(block);
  }

  void pin(Block block) {
    Buffer buffer = bufferMgr.pin(block);
    buffers.put(block, buffer);
    pins.add(block);
  }

  Block pinNew(String fileName, PageFormatter fmtr) {
    Buffer buffer = bufferMgr.pinNew(fileName, fmtr);
    Block block = buffer.block();
    buffers.put(block, buffer);
    pins.add(block);
    return block;
  }

  void unpin(Block block) {
    Buffer buffer = buffers.get(block);
    bufferMgr.unpin(buffer);
    pins.remove(block);
    if (!pins.contains(block))
      buffers.remove(block);
  }

  void unpinAll() {
    for (Block block : pins) {
      Buffer buffer = buffers.get(block);
      bufferMgr.unpin(buffer);
    }
    buffers.clear();
    pins.clear();
  }
}
