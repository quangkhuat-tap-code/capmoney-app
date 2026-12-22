package com.example.comgroupcapmoney.ui.wallets;

final class TransferValidator {

    enum Result { OK, SAME_WALLET, INVALID_AMOUNT, NOT_ENOUGH_BALANCE }

    static Result validate(int fromId, int toId, long amount, double balance) {
        if (fromId == toId) {
            return Result.SAME_WALLET;
        }
        if (amount <= 0) {
            return Result.INVALID_AMOUNT;
        }
        if (amount > balance) {
            return Result.NOT_ENOUGH_BALANCE;
        }
        return Result.OK;
    }

    private TransferValidator() {}
}
