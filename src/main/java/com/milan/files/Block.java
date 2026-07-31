package com.milan.files;

/*
 * pojo representing n-th block in a file.
 * doesn't hold contents of the block, instead
 * that is the job of the Page object
 */
public class Block {
  private String fileName;
  private int blockNum;

  public Block(String filename, int blknum) {
    this.fileName = filename;
    this.blockNum = blknum;
  }

  public String getFileName() {
    return fileName;
  }

  public int getBlockNum() {
    return blockNum;
  }

  @Override
  public int hashCode() {
    return super.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    Block blk = (Block) obj;
    return fileName.equals(blk.fileName) && (blockNum == blk.blockNum);
  }

  @Override
  public String toString() {
    return "Block [filename=" + fileName + ", blkNum=" + blockNum + "]";
  }

}
