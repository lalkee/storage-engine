package com.milan.record;

import static com.milan.files.Page.BLOCK_SIZE;
import static com.milan.files.Page.INT_SIZE;

import com.milan.files.Block;
import com.milan.transaction.Transaction;

/**
 * used for managing records inside single block
 */
public class RecordPage {
  public static final int EMPTY = 0, INUSE = 1;

  private Block block;
  private TableInfo tableInfo;
  private Transaction transaction;
  /**
   * besides data saved in record itself, an integer
   * representing whether the record is empty or in-use.
   * records are deleted by simply setting their flag from
   * INUSE to EMPTY, while old data stays on disk until
   * it is overwritten
   */
  private int slotSize;
  private int currentSlot = -1;

  public RecordPage(Block block, TableInfo tableInfo, Transaction transaction) {
    this.block = block;
    this.tableInfo = tableInfo;
    this.transaction = transaction;
    slotSize = tableInfo.getRecordLen() + INT_SIZE;
    transaction.pin(block);
  }

  public void close() {
    if (block != null) {
      transaction.unpin(block);
      block = null;
    }
  }

  public boolean next() {
    return searchFor(INUSE);
  }

  public int getInt(String fieldName) {
    int position = fieldPos(fieldName);
    return transaction.getInt(block, position);
  }

  public String getString(String fieldName) {
    int position = fieldPos(fieldName);
    return transaction.getString(block, position);
  }

  public void setInt(String fieldName, int val) {
    int position = fieldPos(fieldName);
    transaction.setInt(block, position, val);
  }

  public void setString(String fieldName, String val) {
    int position = fieldPos(fieldName);
    transaction.setString(block, position, val);
  }

  public void delete() {
    int position = currentPos();
    transaction.setInt(block, position, EMPTY);
  }

  public boolean insert() {
    currentSlot = -1;
    boolean found = searchFor(EMPTY);
    if (found) {
      int position = currentPos();
      transaction.setInt(block, position, INUSE);
    }
    return found;
  }

  public void moveToId(int id) {
    currentSlot = id;
  }

  public int currentId() {
    return currentSlot;
  }

  private int fieldPos(String fieldName) {
    int offset = INT_SIZE + tableInfo.offset(fieldName);
    return currentPos() + offset;
  }

  private boolean searchFor(int flag) {
    currentSlot++;
    while (isValidSlot()) {
      int position = currentPos();
      if (transaction.getInt(block, position) == flag)
        return true;
      currentSlot++;
    }
    return false;
  }

  private int currentPos() {
    return currentSlot * slotSize;
  }

  private boolean isValidSlot() {
    return currentPos() + slotSize <= BLOCK_SIZE;
  }
}
