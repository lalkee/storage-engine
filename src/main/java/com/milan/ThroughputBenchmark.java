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
import java.util.concurrent.atomic.AtomicInteger;

public class ThroughputBenchmark {

  static final int TX_PER_THREAD = 50;
  static final int INSERTS_PER_TX = 10;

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

  public static void main(String[] args) throws InterruptedException {
    int[] threadCounts = { 1, 4, 8 };

    for (int numThreads : threadCounts) {
      String dbName = "throughputdb_" + numThreads;
      deleteDatabase(dbName);
      FileMgrInterface fileMgr = new FileMgr(dbName);
      LogMgrInterface logMgr = new LogMgr(dbName + ".log", fileMgr);
      BufferMgrInterface bufferMgr = new BufferMgr(16, logMgr, fileMgr);

      Schema schema = new Schema();
      schema.addIntField("id");
      schema.addStringField("payload", 20);
      TableInfo ti = new TableInfo("bench_table", schema);

      AtomicInteger txCounter = new AtomicInteger(1);
      Thread[] threads = new Thread[numThreads];

      long start = System.nanoTime();

      for (int t = 0; t < numThreads; t++) {
        threads[t] = new Thread(() -> {
          for (int i = 0; i < TX_PER_THREAD; i++) {
            int txNum = txCounter.getAndIncrement();
            Transaction tx = new Transaction(
                new RecoveryMgr(txNum, logMgr, bufferMgr),
                new ConcurrencyMgr(),
                bufferMgr,
                fileMgr);
            RecordFile rf = new RecordFile(ti, tx);
            TableScan scan = new TableScan(ti, rf);

            for (int j = 0; j < INSERTS_PER_TX; j++) {
              scan.insert();
              scan.setInt("id", txNum * 1000 + j);
              scan.setString("payload", "row" + j);
            }
            scan.close();
            tx.commit();
          }
        });
      }

      for (Thread th : threads)
        th.start();
      for (Thread th : threads)
        th.join();

      long elapsedNanos = System.nanoTime() - start;
      double elapsedSec = elapsedNanos / 1_000_000_000.0;
      int totalTx = numThreads * TX_PER_THREAD;
      double tps = totalTx / elapsedSec;

      System.out.printf("Threads=%d  totalTx=%d  time=%.3fs  TPS=%.1f%n",
          numThreads, totalTx, elapsedSec, tps);
    }
  }
}
