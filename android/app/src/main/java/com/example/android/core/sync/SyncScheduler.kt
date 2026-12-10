package com.example.android.core.sync

interface SyncScheduler {
    fun enqueue(accountId: String)
    fun cancel(accountId: String)
}