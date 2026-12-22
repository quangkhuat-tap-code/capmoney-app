package com.example.comgroupcapmoney.ui.wallets;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TransferValidatorTest {

    @Test
    public void validate_returnsSameWalletWhenIdsMatch() {
        assertEquals(TransferValidator.Result.SAME_WALLET,
                TransferValidator.validate(1, 1, 100, 1000));
    }

    @Test
    public void validate_rejectsZeroAndNegativeAmounts() {
        assertEquals(TransferValidator.Result.INVALID_AMOUNT,
                TransferValidator.validate(1, 2, 0, 1000));
        assertEquals(TransferValidator.Result.INVALID_AMOUNT,
                TransferValidator.validate(1, 2, -1, 1000));
    }

    @Test
    public void validate_rejectsAmountAboveBalance() {
        assertEquals(TransferValidator.Result.NOT_ENOUGH_BALANCE,
                TransferValidator.validate(1, 2, 1001, 1000));
    }

    @Test
    public void validate_acceptsAmountEqualToBalance() {
        assertEquals(TransferValidator.Result.OK,
                TransferValidator.validate(1, 2, 1000, 1000));
    }

    @Test
    public void validate_acceptsAmountBelowBalance() {
        assertEquals(TransferValidator.Result.OK,
                TransferValidator.validate(1, 2, 999, 1000));
    }
}
