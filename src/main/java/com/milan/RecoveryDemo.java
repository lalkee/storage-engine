package com.milan;

import com.milan.buffer.Buffer;
import com.milan.buffer.BufferMgr;
import com.milan.files.Block;
import com.milan.files.FileMgr;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.interfaces.LogMgrInterface;
import com.milan.log.LogMgr;
import com.milan.log.LogRecordReader;
import com.milan.transaction.Transaction;
import com.milan.transaction.concurrency.ConcurrencyMgr;
import com.milan.transaction.recovery.LogRecordType;
import com.milan.transaction.recovery.RecoveryMgr;

import com.milan.transaction.recovery.LogRecord;
import com.milan.transaction.recovery.LogRecordIterator;

public class RecoveryDemo {
    public static void main(String[] args) {
        String dbName = "recoverydb";
        String fileName = "testfile";

        FileMgrInterface fileMgr = new FileMgr(dbName);
        LogMgrInterface logMgr = new LogMgr(dbName + ".log", fileMgr);
        BufferMgrInterface bufferMgr = new BufferMgr(8, logMgr, fileMgr);

        Block b1 = new Block(fileName, 0);
        Block b2 = new Block(fileName, 1);

        /*
        we write integer 50 directly on disk,
        once in the beggining of file, and second
        time starting on 20th byte
        using dummy txNum 0 for initialization.
         */
        Buffer buff = bufferMgr.pin(b1);
        buff.setInt(0, 50, 0, -1);
        bufferMgr.unpin(buff);
        buff = bufferMgr.pin(b2);
        buff.setInt(20, 50, 0, -1);
        bufferMgr.unpin(buff);
        
        // flush the initial changes to disk
        bufferMgr.flushAll(0);

        /*
        we start transactions
         */
        Transaction tx1 = new Transaction(new RecoveryMgr(1, logMgr, bufferMgr), new ConcurrencyMgr(), bufferMgr, fileMgr);
        tx1.pin(b1);
        tx1.setInt(b1, 0, 100);
        // no tx1.commit();
        Transaction tx2 = new Transaction(new RecoveryMgr(2, logMgr, bufferMgr), new ConcurrencyMgr(), bufferMgr, fileMgr);
        tx2.pin(b2);
        tx2.setInt(b2, 20, 100);
        tx2.commit();

        /*
        imagine our dbms crashes here, new buffer manager is initialized
         */
        bufferMgr = new BufferMgr(8, logMgr, fileMgr);

        /*
        recovery process starts.
        in real dbms, this would be done every time dbms is started.
         */
        RecoveryMgr recoveryMgr = new RecoveryMgr(0, logMgr, bufferMgr);
        recoveryMgr.recover(); 

        Buffer recoveredBuff = bufferMgr.pin(b1);
        int val = recoveredBuff.getInt(0);
        bufferMgr.unpin(recoveredBuff);
        System.out.println(val); //output: 50
        recoveredBuff = bufferMgr.pin(b2);
        val = recoveredBuff.getInt(20);
        bufferMgr.unpin(recoveredBuff); //output 100
        System.out.println(val);
        /*
        recovery manager recovers database to durable state by
        going through log history in reverse order. if it
        finds some action that was done by transaction that was not
        commited yet, it reverts that specific change.
        old value is saved as part of SETINT record, so it
        can be recovered if needed. see log bellow.
         */

        System.out.println("\n==== Log ====");
        LogRecordIterator iter = new LogRecordIterator(logMgr);
        while (iter.hasNext()) {
            System.out.println(iter.next().toString());
        }
        /* output
       ==== Log ====
        <CHECKPOINT>
        <START 0>
        <COMMIT 2>
        <SETINT 2 Block [filename=testfile, blkNum=1] 20 50>
        <START 2>
        <SETINT 1 Block [filename=testfile, blkNum=0] 0 50>
        <START 1>
        */

    }
}
