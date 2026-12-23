package org.nailyourinterview.lld.pub_sub.enums;

// Where a new subscription starts to read
public enum StartFrom {
    EARLIEST,   // from offset 0: the full history
    LATEST      // only messages published from now on
}
