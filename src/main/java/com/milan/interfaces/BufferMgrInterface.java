package com.milan.interfaces;

import com.milan.buffer.Buffer;
import com.milan.buffer.PageFormatter;
import com.milan.files.Block;

public interface BufferMgrInterface {
    Buffer pin(Block block);
    Buffer pinNew(String filename, PageFormatter fmtr);
    void unpin(Buffer buffer);
    void flushAll(int txNum);
    int available();
}
