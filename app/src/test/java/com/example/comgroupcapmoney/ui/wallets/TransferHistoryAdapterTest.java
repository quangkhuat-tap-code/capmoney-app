package com.example.comgroupcapmoney.ui.wallets;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TransferHistoryAdapterTest {

    @Test
    public void shortDate_formatsServerDate() {
        assertEquals("21/10 09:15", TransferHistoryAdapter.shortDate("2026-10-21 09:15:00"));
    }

    @Test
    public void shortDate_returnsEmptyForNullOrMissingTime() {
        assertEquals("", TransferHistoryAdapter.shortDate(null));
        assertEquals("", TransferHistoryAdapter.shortDate("2026-10-21"));
    }
}
