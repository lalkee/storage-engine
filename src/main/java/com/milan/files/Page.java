package com.milan.files;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;

import com.milan.interfaces.FileMgrInterface;
import com.milan.interfaces.PageInterface;

/**
 * an in memory buffer that is used for
 * interacting with the contents of block
 */
public class Page implements PageInterface {
  //number of bytes in a block
  public static final int BLOCK_SIZE = 400;
  public static final int INT_SIZE = Integer.SIZE / Byte.SIZE;

  /**
   * string is represented as byte encoding
   * preceded by integer representing the number of bytes
   * in this encoding
   */
  public static final int STR_SIZE(int n) {
    float bytesPerChar = Charset.defaultCharset().newEncoder().maxBytesPerChar();
    return INT_SIZE + (n * (int) bytesPerChar);
  }

  private final ByteBuffer contents = ByteBuffer.allocateDirect(BLOCK_SIZE);
  private final FileMgrInterface fileMgr;

  public Page(FileMgrInterface fileMgr) {
    this.fileMgr = fileMgr;
  }

  public synchronized void read(Block block) {
    fileMgr.read(block, contents);
  }

  public synchronized void write(Block block) {
    fileMgr.write(block, contents);
  }

  public Block append(String fileName) {
    return fileMgr.append(fileName, contents);
  }

  public synchronized int getInt(int offset) {
    contents.position(offset);
    return contents.getInt();
  }

  public synchronized void setInt(int offset, int val) {
    contents.position(offset);
    contents.putInt(val);
  }

  public synchronized String getString(int offset) {
    contents.position(offset);
    int len = contents.getInt();
    byte[] byteval = new byte[len];
    contents.get(byteval);
    return new String(byteval);
  }

  public synchronized void setString(int offset, String val) {
    contents.position(offset);
    byte[] byteval = val.getBytes();
    contents.putInt(byteval.length);
    contents.put(byteval);
  }
}
