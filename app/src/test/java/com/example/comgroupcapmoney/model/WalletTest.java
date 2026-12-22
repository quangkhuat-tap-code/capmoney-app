package com.example.comgroupcapmoney.model;

import com.google.gson.Gson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WalletTest {

    private final Gson gson = new Gson();

    @Test
    public void isBankWallet_uuTienTypeTuServer() {
        assertTrue(Wallet.isBankWallet("bank", "Tiền mặt"));
        assertFalse(Wallet.isBankWallet("cash", "Ngân hàng ACB"));
        assertFalse(Wallet.isBankWallet("saving", "Tiết kiệm"));
    }

    @Test
    public void isBankWallet_chuaCoType_doanTheoTen() {
        assertTrue(Wallet.isBankWallet(null, "Ngân hàng"));
        assertTrue(Wallet.isBankWallet(null, "Vietcombank"));
        assertTrue(Wallet.isBankWallet(null, "Tiền CK"));
        assertFalse(Wallet.isBankWallet(null, "Tiền mặt"));
        assertFalse(Wallet.isBankWallet(null, "Ví Momo"));
        assertFalse(Wallet.isBankWallet(null, "Quỹ đi chơi"));
        assertFalse(Wallet.isBankWallet(null, null));
    }

    @Test
    public void isDefault_docBooleanVaSo() {
        assertTrue(gson.fromJson("{\"is_default\":true}", Wallet.class).isDefault());
        assertTrue(gson.fromJson("{\"is_default\":1}", Wallet.class).isDefault());
        assertFalse(gson.fromJson("{\"is_default\":false}", Wallet.class).isDefault());
        assertFalse(gson.fromJson("{\"is_default\":0}", Wallet.class).isDefault());
        assertFalse(gson.fromJson("{}", Wallet.class).isDefault());
    }

    @Test
    public void isSaving_chiDungVoiTypeSaving() {
        assertTrue(gson.fromJson("{\"type\":\"saving\"}", Wallet.class).isSaving());
        assertFalse(gson.fromJson("{\"type\":\"cash\"}", Wallet.class).isSaving());
        assertFalse(gson.fromJson("{\"type\":\"bank\"}", Wallet.class).isSaving());
        assertFalse(gson.fromJson("{}", Wallet.class).isSaving());
    }

    @Test
    public void getTypeEmoji_traDungBieuTuong() {
        assertEquals("💵", gson.fromJson("{\"type\":\"cash\"}", Wallet.class).getTypeEmoji());
        assertEquals("🏦", gson.fromJson("{\"type\":\"bank\"}", Wallet.class).getTypeEmoji());
        assertEquals("🐷", gson.fromJson("{\"type\":\"saving\"}", Wallet.class).getTypeEmoji());
        assertEquals("👛", gson.fromJson("{\"type\":\"other\"}", Wallet.class).getTypeEmoji());
        assertEquals("👛", gson.fromJson("{}", Wallet.class).getTypeEmoji());
    }
}
