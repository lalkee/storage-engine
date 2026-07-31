package com.milan.record;

public class RecordId {
  private int blockNum;
  private int id;

  public RecordId(int blockNum, int id) {
    this.blockNum = blockNum;
    this.id = id;
  }

  public int getBlockNum() {
    return blockNum;
  }

  public int getId() {
    return id;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    RecordId other = (RecordId) obj;
    if (blockNum != other.blockNum)
      return false;
    if (id != other.id)
      return false;
    return true;
  }

}
