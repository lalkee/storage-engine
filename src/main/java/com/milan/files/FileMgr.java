package com.milan.files;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.Map;
import static com.milan.files.Page.BLOCK_SIZE;

/**
 * file menager provides way to read content of file block
 * to byte buffer and writing/appending content to the file block.
 * used by Page class.
 */
import com.milan.interfaces.FileMgrInterface;

//provides methods for interacting with file blocks
public class FileMgr implements FileMgrInterface {
  private File dbDirectory;
  private boolean isNew;
  private Map<String, FileChannel> openFiles = new HashMap<>();

  /**
   * constructor creates directory in home dir where
   * all table and log files will be located
   */
  public FileMgr(String dbName) {
    dbDirectory = new File("databases", dbName);
    this.isNew = !dbDirectory.exists();

    if (isNew && !dbDirectory.mkdir()) {
      throw new RuntimeException("cannot create " + dbName);
    }
  }

  //reads contents of a disk block into bytebuffer
  public synchronized void read(Block block, ByteBuffer byteBuffer) {
    try {
      byteBuffer.clear();
      FileChannel fileChannel = getFile(block.getFileName());
      fileChannel.read(byteBuffer, block.getBlockNum() * BLOCK_SIZE);
    } catch (Exception e) {
      throw new RuntimeException("cannot read block " + block);
    }
  }

  //writes contents of a bytebuffer into an existing disk block
  public synchronized void write(Block block, ByteBuffer byteBuffer) {
    try {
      byteBuffer.rewind();
      FileChannel fileChannel = getFile(block.getFileName());
      fileChannel.write(byteBuffer, block.getBlockNum() * BLOCK_SIZE);
    } catch (Exception e) {
      throw new RuntimeException("cannot read block " + block);
    }
  }

  //creates new block at the end of the file
  public synchronized Block append(String fileName, ByteBuffer byteBuffer) {
    int newBlockNumber = blockCount(fileName);
    Block blk = new Block(fileName, newBlockNumber);
    write(blk, byteBuffer);
    return blk;
  }

  public boolean isNew() {
    return isNew;
  }

  //number of blocks in a file
  public synchronized int blockCount(String fileName) {
    try {
      FileChannel fc = getFile(fileName);
      return (int) (fc.size() / BLOCK_SIZE);
    } catch (IOException e) {
      throw new RuntimeException("cannot access " + fileName);
    }
  }

  private FileChannel getFile(String fileName) throws IOException {
    FileChannel fc = openFiles.get(fileName);
    if (fc == null) {
      File dbTable = new File(dbDirectory, fileName);
      RandomAccessFile f = new RandomAccessFile(dbTable, "rws");
      fc = f.getChannel();
      openFiles.put(fileName, fc);
    }
    return fc;
  }
}
