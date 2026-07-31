package com.milan.interfaces;

import com.milan.buffer.Buffer;

public interface RecoveryMgrInterface {
    void commit();
    void rollback();
    void recover();
    int setInt(Buffer buff, int offset, int newval);
    int setString(Buffer buff, int offset, String newval);
}
