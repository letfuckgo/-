package com.library.service;

/**
 * 定时任务：扫描超期未还借阅并生成/更新罚款金额。
 */
public interface OverdueFineSchedulerService {

    void processOverdueBorrows();
}
