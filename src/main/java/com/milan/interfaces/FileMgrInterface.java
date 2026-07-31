package com.milan.interfaces;

import com.milan.files.Block;
import java.nio.ByteBuffer;

public interface FileMgrInterface {
    void read(Block block, ByteBuffer byteBuffer);
    void write(Block block, ByteBuffer byteBuffer);
    Block append(String filename, ByteBuffer byteBuffer);
    boolean isNew();
    int blockCount(String filename);
}
