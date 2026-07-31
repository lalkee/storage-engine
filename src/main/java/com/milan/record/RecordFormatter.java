package com.milan.record;

import static com.milan.files.Page.BLOCK_SIZE;
import static com.milan.files.Page.INT_SIZE;

import static com.milan.record.RecordPage.EMPTY;
import static java.sql.Types.INTEGER;

import com.milan.buffer.PageFormatter;
import com.milan.interfaces.PageInterface;

public class RecordFormatter implements PageFormatter {
  private TableInfo tableInfo;

  public RecordFormatter(TableInfo tableInfo) {
    this.tableInfo = tableInfo;
  }

  @Override
  public void format(PageInterface page) {
    int recordSize = tableInfo.getRecordLen() + INT_SIZE;
    for (int pos = 0; pos + recordSize <= BLOCK_SIZE; pos += recordSize) {
      page.setInt(pos, EMPTY);
      makeDefaultRecord(page, pos);
    }
  }

  private void makeDefaultRecord(PageInterface page, int pos) {
    for (String fieldName : tableInfo.getSchema().fields()) {
      int offset = tableInfo.offset(fieldName);
      if (tableInfo.getSchema().type(fieldName) == INTEGER)
        page.setInt(pos + INT_SIZE + offset, 0);
      else
        page.setString(pos + INT_SIZE + offset, "");
    }
  }

}
