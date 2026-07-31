package com.milan.log;

import static com.milan.files.Page.INT_SIZE;
import static com.milan.files.Page.STR_SIZE;
import com.milan.files.Page;

/**
 * provides ability to read values of a log record.
 * it doesn't know if next value is int or string, so it is
 * users responsibility to know structure of log record.
 */
public class LogRecordReader {
  private Page page;
  private int pos;

  public LogRecordReader(Page page, int pos) {
    this.page = page;
    this.pos = pos;
  }

  public int nextInt() {
    int result = page.getInt(pos);
    pos += INT_SIZE;
    return result;
  }

  public String nextString() {
    String result = page.getString(pos);
    pos += STR_SIZE(result.length());
    return result;
  }
}
