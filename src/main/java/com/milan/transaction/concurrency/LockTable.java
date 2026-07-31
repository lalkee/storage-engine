package com.milan.transaction.concurrency;

import java.util.HashMap;
import java.util.Map;

import com.milan.files.Block;

/**
 * maintains map of all locked blocks.
 * deadlock prevention is archived by timeout mechanism.
 * it's up to client to handle LockAbortException.
 */
public class LockTable {

  private static final long MAX_TIME = 10000;

  /**
   * -1 denotes exclusive lock, while value greater than 0
   * represents number shared locks
   */
  private Map<Block, Integer> locks = new HashMap<>();

  /**
   * used when transaction needs to read a block.
   * multiple transactions can hold shared lock on same block,
   * if block already has exclusive lock the requester must wait
   */
  public synchronized void sLock(Block block) {
    try {
      long timestamp = System.currentTimeMillis();
      while (hasXlock(block) && !waitingTooLong(timestamp))
        wait(MAX_TIME);
      if (hasXlock(block))
        throw new LockAbortException();
      int val = getLockVal(block);
      locks.put(block, val + 1);
    } catch (InterruptedException e) {
      throw new LockAbortException();
    }
  }

  /**
   * used when transaction needs to write to a block.
   * if any other transaction has any lock on this block,
   * requester must wait
   */
  synchronized void xLock(Block block) {
    try {
      long timestamp = System.currentTimeMillis();
      while (hasOtherSLocks(block) && !waitingTooLong(timestamp))
        wait(MAX_TIME);
      if (hasOtherSLocks(block))
        throw new LockAbortException();
      locks.put(block, -1);
    } catch (InterruptedException e) {
      throw new LockAbortException();
    }
  }

  synchronized void unlock(Block block) {
    int val = getLockVal(block);
    if (val > 1)
      locks.put(block, val - 1);
    else {
      locks.remove(block);
      notifyAll();
    }
  }

  private boolean hasXlock(Block block) {
    return getLockVal(block) < 0;
  }

  private boolean hasOtherSLocks(Block block) {
    return getLockVal(block) > 1;
  }

  private boolean waitingTooLong(long startTime) {
    return System.currentTimeMillis() - startTime > MAX_TIME;
  }

  private int getLockVal(Block block) {
    Integer ival = locks.get(block);
    return (ival == null) ? 0 : ival;
  }
}
