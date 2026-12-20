package com.example.comgroupcapmoney.ui.capture;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AmountCalculatorTest {

    private static void type(AmountCalculator c, long value) {
        for (char ch : String.valueOf(value).toCharArray()) {
            c.appendDigit(ch - '0');
        }
    }

    @Test
    public void go_so_va_000() {
        AmountCalculator c = new AmountCalculator();
        type(c, 25);
        c.appendTripleZero();
        assertEquals(25_000, c.getOperand());
    }

    @Test
    public void cong_tru_tinh_trai_sang_phai() {
        AmountCalculator c = new AmountCalculator();
        type(c, 50_000);
        c.pressOperator(AmountCalculator.OP_ADD);
        type(c, 30_000);
        c.pressOperator(AmountCalculator.OP_SUB);
        type(c, 10_000);
        assertEquals(70_000, c.preview());
        assertEquals(AmountCalculator.OK, c.evaluate());
        assertEquals(70_000, c.getOperand());
        assertFalse(c.hasPendingOp());
    }

    @Test
    public void nhan_chia_lam_tron() {
        AmountCalculator c = new AmountCalculator();
        type(c, 100_000);
        c.pressOperator(AmountCalculator.OP_DIV);
        type(c, 3);
        assertEquals(AmountCalculator.OK, c.evaluate());
        assertEquals(33_333, c.getOperand());

        c.pressOperator(AmountCalculator.OP_MUL);
        type(c, 3);
        assertEquals(AmountCalculator.OK, c.evaluate());
        assertEquals(99_999, c.getOperand());
    }

    @Test
    public void chia_cho_0_coi_nhu_chua_go_ve_phai() {
        AmountCalculator c = new AmountCalculator();
        type(c, 10_000);
        c.pressOperator(AmountCalculator.OP_DIV);
        type(c, 0);
        // go 0 khong doi operand nen ve phai van trong: Xong lay ve trai
        assertEquals(AmountCalculator.OK, c.evaluate());
        assertEquals(10_000, c.getOperand());

        c.pressOperator(AmountCalculator.OP_DIV);
        type(c, 5);
        c.backspace(); // xoa 5 -> ve phai = 0
        c.appendDigit(0);
        assertEquals(AmountCalculator.OK, c.evaluate());
        assertEquals(10_000, c.getOperand());
    }

    @Test
    public void ket_qua_khong_duong_bao_loi() {
        AmountCalculator c = new AmountCalculator();
        type(c, 10_000);
        c.pressOperator(AmountCalculator.OP_SUB);
        type(c, 20_000);
        assertEquals(0, c.preview());
        assertEquals(AmountCalculator.ERR_NOT_POSITIVE, c.evaluate());
        assertTrue(c.hasPendingOp());
    }

    @Test
    public void tran_so_bao_loi() {
        AmountCalculator c = new AmountCalculator();
        type(c, 900_000_000_000L);
        c.pressOperator(AmountCalculator.OP_MUL);
        type(c, 2);
        assertEquals(AmountCalculator.ERR_TOO_LARGE, c.evaluate());
    }

    @Test
    public void doi_phep_tinh_va_xoa_lui() {
        AmountCalculator c = new AmountCalculator();
        type(c, 5_000);
        c.pressOperator(AmountCalculator.OP_ADD);
        c.pressOperator(AmountCalculator.OP_MUL);
        assertEquals(AmountCalculator.OP_MUL, c.getOp());
        c.backspace(); // bo phep tinh, quay ve 5000
        assertFalse(c.hasPendingOp());
        assertEquals(5_000, c.getOperand());
        c.clear();
        assertEquals(0, c.preview());
    }
}
