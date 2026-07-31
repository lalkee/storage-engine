package com.milan.interfaces;

import com.milan.files.Block;

public interface ConcurrencyMgrInterface {
    void sLock(Block block);
    void xLock(Block block);
    void release();
}
