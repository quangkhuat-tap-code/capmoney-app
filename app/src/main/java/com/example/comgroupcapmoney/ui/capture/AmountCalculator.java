package com.example.comgroupcapmoney.ui.capture;

/**
 * Bo tinh cua ban phim so o man ghi chi tieu: go so, 000, xoa lui, C va 4 phep tinh + − × ÷.
 * Tinh lan luot tu trai sang phai (giong may tinh bo tui), so tien la so nguyen dong.
 * Tach khoi Activity de unit test duoc.
 */
public class AmountCalculator {

    public static final long MAX_AMOUNT = 999_999_999_999L;

    public static final char OP_NONE = 0;
    public static final char OP_ADD = '+';
    public static final char OP_SUB = '−';
    public static final char OP_MUL = '×';
    public static final char OP_DIV = '÷';

    public static final int OK = 0;
    public static final int ERR_DIV_ZERO = 1;
    public static final int ERR_NOT_POSITIVE = 2;
    public static final int ERR_TOO_LARGE = 3;

    /** So dang go. */
    private long operand;
    /** Ket qua da tinh o ben trai phep tinh dang cho. */
    private long pending;
    private char op = OP_NONE;
    private int error = OK;

    public long getOperand() { return operand; }
    public long getPending() { return pending; }
    public char getOp() { return op; }
    public boolean hasPendingOp() { return op != OP_NONE; }

    public void appendDigit(int digit) {
        if (digit < 0 || digit > 9) return;
        if (operand > (MAX_AMOUNT - digit) / 10) return;
        operand = operand * 10 + digit;
    }

    public void appendTripleZero() {
        if (operand == 0 || operand > MAX_AMOUNT / 1000) return;
        operand = operand * 1000;
    }

    /** Xoa 1 chu so; dang trong ve phai cua phep tinh thi bo phep tinh. */
    public void backspace() {
        if (operand > 0) {
            operand = operand / 10;
        } else if (op != OP_NONE) {
            operand = pending;
            pending = 0;
            op = OP_NONE;
        }
    }

    public void clear() {
        operand = 0;
        pending = 0;
        op = OP_NONE;
    }

    /** Dat thang so tien (sua giao dich, doc tu hoa don). */
    public void set(long amount) {
        clear();
        operand = Math.max(0, Math.min(amount, MAX_AMOUNT));
    }

    /**
     * Bam 1 phep tinh. Dang co phep tinh cho va da go ve phai thi tinh truoc;
     * chua go ve phai thi chi doi phep tinh. Chua go gi thi bo qua.
     */
    public int pressOperator(char newOp) {
        if (op != OP_NONE) {
            if (operand == 0) {
                op = newOp;
                return OK;
            }
            Long r = apply(pending, op, operand);
            if (r == null) return error;
            pending = r;
            operand = 0;
            op = newOp;
            return OK;
        }
        if (operand == 0) return OK;
        pending = operand;
        operand = 0;
        op = newOp;
        return OK;
    }

    /** Chot ket qua (nut Xong). OK thi ket qua nam o {@link #getOperand()}. */
    public int evaluate() {
        long result;
        if (op == OP_NONE) {
            result = operand;
        } else if (operand == 0) {
            result = pending;
        } else {
            Long r = apply(pending, op, operand);
            if (r == null) return error;
            result = r;
        }
        if (result <= 0) return ERR_NOT_POSITIVE;
        clear();
        operand = result;
        return OK;
    }

    /** So tien tam tinh de luu vao ViewModel; loi hoac am thi tra 0. */
    public long preview() {
        long result;
        if (op == OP_NONE) {
            result = operand;
        } else if (operand == 0) {
            result = pending;
        } else {
            Long r = apply(pending, op, operand);
            result = r != null ? r : 0;
        }
        return Math.max(0, result);
    }

    private Long apply(long a, char o, long b) {
        long r;
        switch (o) {
            case OP_ADD:
                r = a + b;
                break;
            case OP_SUB:
                r = a - b;
                break;
            case OP_MUL:
                if (b != 0 && Math.abs(a) > MAX_AMOUNT / b) {
                    error = ERR_TOO_LARGE;
                    return null;
                }
                r = a * b;
                break;
            case OP_DIV:
                if (b == 0) {
                    error = ERR_DIV_ZERO;
                    return null;
                }
                r = Math.round((double) a / b);
                break;
            default:
                r = b;
        }
        if (r > MAX_AMOUNT) {
            error = ERR_TOO_LARGE;
            return null;
        }
        return r;
    }
}
