package com.milan.interfaces;

import com.milan.files.Block;

public interface PageInterface {
    void read(Block block);
    void write(Block block);
    Block append(String fileName);
    int getInt(int offset);
    void setInt(int offset, int val);
    String getString(int offset);
    void setString(int offset, String val);
}
