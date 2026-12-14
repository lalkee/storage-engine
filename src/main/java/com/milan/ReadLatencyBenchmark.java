package com.milan;

import com.milan.buffer.BufferMgr;
import com.milan.files.FileMgr;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.interfaces.LogMgrInterface;
import com.milan.log.LogMgr;
import com.milan.record.RecordFile;
import com.milan.record.Schema;
import com.milan.record.TableInfo;
import com.milan.scan.TableScan;
import com.milan.transaction.Transaction;
import com.milan.transaction.concurrency.ConcurrencyMgr;
import com.milan.transaction.recovery.RecoveryMgr;

import java.io.File;
import java.util.Arrays;

public class ReadLatencyBenchmark {
  static final int NUM_RECORDS = 2000;
  static final int NUM_BUFFERS = 8;

  private static void deleteDatabase(String dbName) {
    File dir = new File("databases/" + dbName);
    if (dir.exists()) {
      File[] files = dir.listFiles();
      if (files != null) {
        for (File file : files) {
          file.delete();
        }
      }
      dir.delete();
    }
  }

  public static void main(String[] args) {
    String dbName = "latencydb";
    deleteDatabase(dbName);
    FileMgrInterface fileMgr = new FileMgr(dbName);
    LogMgrInterface logMgr = new LogMgr(dbName + ".log", fileMgr);
    BufferMgrInterface bufferMgr = new BufferMgr(NUM_BUFFERS, logMgr, fileMgr);

    Schema schema = new Schema();
    schema.addIntField("id");
    schema.addStringField("payload", 20);
    TableInfo ti = new TableInfo("latency_table", schema);

    Transaction insertTx = new Transaction(
        new RecoveryMgr(1, logMgr, bufferMgr), new ConcurrencyMgr(), bufferMgr, fileMgr);
    RecordFile rfInsert = new RecordFile(ti, insertTx);
    TableScan insertScan = new TableScan(ti, rfInsert);
    for (int i = 0; i < NUM_RECORDS; i++) {
      insertScan.insert();
      insertScan.setInt("id", i);
      insertScan.setString("payload", "row" + i);
    }
    insertScan.close();
    insertTx.commit();

    bufferMgr = new BufferMgr(NUM_BUFFERS, logMgr, fileMgr);

    Transaction readTx = new Transaction(
        new RecoveryMgr(2, logMgr, bufferMgr), new ConcurrencyMgr(), bufferMgr, fileMgr);
    RecordFile rf = new RecordFile(ti, readTx);
    TableScan scan = new TableScan(ti, rf);

    long[] coldLatencies = new long[NUM_RECORDS];
    for (int i = 0; i < NUM_RECORDS; i++) {
      long t0 = System.nanoTime();

      scan.beforeFirst();
      int val = -1;
      while (scan.next()) {
        if (scan.getInt("id") == i) {
          val = scan.getInt("id");
          break;
        }
      }

      long t1 = System.nanoTime();
      coldLatencies[i] = t1 - t0;
    }
    scan.close();
    readTx.commit();

    printStats("COLD (samo čitanje, hladan buffer pool)", coldLatencies);
  }

  static void printStats(String label, long[] latenciesNanos) {
    long[] sorted = latenciesNanos.clone();
    Arrays.sort(sorted);
    double avgUs = Arrays.stream(sorted).average().orElse(0) / 1000.0;
    double p95Us = sorted[(int) (sorted.length * 0.95)] / 1000.0;
    double p99Us = sorted[(int) (sorted.length * 0.99)] / 1000.0;
    System.out.printf("%s: avg=%.2fµs  p95=%.2fµs  p99=%.2fµs  n=%d%n",
        label, avgUs, p95Us, p99Us, sorted.length);
  }
}
