package com.milan.transaction.concurrency;

import java.util.HashMap;
import java.util.Map;

import com.milan.files.Block;

import com.milan.interfaces.ConcurrencyMgrInterface;

/**
 * each transaction has its own concurrency manager.
 * holds global lock table and manages lock state of
 * individual transaction.
 */
public class ConcurrencyMgr implements ConcurrencyMgrInterface {
  private static LockTable lockTable = new LockTable();
  private Map<Block, String> locks = new HashMap<>();

  public void sLock(Block block) {
    if (locks.get(block) == null) {
      lockTable.sLock(block);
      locks.put(block, "S");
    }
  }

  public void xLock(Block block) {
    if (!hasXLock(block)) {
      sLock(block);
      lockTable.xLock(block);
      locks.put(block, "X");
    }
  }

  public void release() {
    for (Block block : locks.keySet())
      lockTable.unlock(block);
    locks.clear();
  }

  private boolean hasXLock(Block block) {
    String lockType = locks.get(block);
    return lockType != null && lockType.equals("X");
  }
}
