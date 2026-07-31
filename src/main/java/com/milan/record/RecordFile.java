package com.milan.record;

import com.milan.files.Block;
import com.milan.transaction.Transaction;

import com.milan.interfaces.RecordFileInterface;

/**
 * provides a  way of interacting with
 * records of a specific table (= file)
 */
public class RecordFile implements RecordFileInterface {
  private TableInfo tableInfo;
  private Transaction transaction;
  private String fileName;
  private RecordPage recordPage;
  private int currBlockNum;

  public RecordFile(TableInfo tableInfo, Transaction transaction) {
    this.tableInfo = tableInfo;
    this.transaction = transaction;
    fileName = tableInfo.fileName();
    if (transaction.size(fileName) == 0)
      appendBlock();
    beforeFirst();
  }

  public void close() {
    recordPage.close();
  }

  public void beforeFirst() {
    moveTo(0);
  }

  public boolean next() {
    while (true) {
      if (recordPage.next())
        return true;
      if (atLastBlock())
        return false;
      moveTo(currBlockNum + 1);
    }
  }

  public int getInt(String fieldName) {
    return recordPage.getInt(fieldName);
  }

  public String getString(String fieldName) {
    return recordPage.getString(fieldName);
  }

  public void setInt(String fieldName, int val) {
    recordPage.setInt(fieldName, val);
  }

  public void setString(String fieldName, String val) {
    recordPage.setString(fieldName, val);
  }

  public void delete() {
    recordPage.delete();
  }

  public void insert() {
    while (!recordPage.insert()) {
      if (atLastBlock())
        appendBlock();
      moveTo(currBlockNum + 1);
    }
  }

  public RecordId currRecordId() {
    int id = recordPage.currentId();
    return new RecordId(currBlockNum, id);
  }

  private boolean atLastBlock() {
    return currBlockNum == transaction.size(fileName) - 1;
  }

  private void moveTo(int blockNum) {
    if (recordPage != null)
      recordPage.close();
    currBlockNum = blockNum;
    Block block = new Block(fileName, currBlockNum);
    recordPage = new RecordPage(block, tableInfo, transaction);
  }

  private void appendBlock() {
    RecordFormatter formatter = new RecordFormatter(tableInfo);
    transaction.append(fileName, formatter);
  }

  public void moveToRid(RecordId recordId) {
    moveTo(recordId.getBlockNum());
    recordPage.moveToId(recordId.getId());
  }

}
