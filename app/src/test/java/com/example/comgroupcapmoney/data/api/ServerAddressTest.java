package com.example.comgroupcapmoney.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ServerAddressTest {

    @Test
    public void ipWithoutPort_getsDefaultPort5000() {
        assertEquals("http://192.168.1.5:5000", ServerAddress.normalize("192.168.1.5"));
    }

    @Test
    public void ipWithPort_keepsPort() {
        assertEquals("http://192.168.1.5:3000", ServerAddress.normalize(" 192.168.1.5:3000 "));
    }

    @Test
    public void fullUrlWithApiPath_dropsPath() {
        assertEquals("http://192.168.1.5:5000", ServerAddress.normalize("http://192.168.1.5:5000/api/"));
    }

    @Test
    public void httpsWithoutPort_getsDefaultPort5000() {
        assertEquals("https://capmoney.example.com:5000", ServerAddress.normalize("HTTPS://capmoney.example.com"));
    }

    @Test
    public void emulatorAndLocalhost_areAccepted() {
        assertEquals("http://10.0.2.2:5000", ServerAddress.normalize("10.0.2.2:5000"));
        assertEquals("http://localhost:5000", ServerAddress.normalize("localhost"));
    }

    @Test
    public void invalidInput_returnsNull() {
        assertNull(ServerAddress.normalize(null));
        assertNull(ServerAddress.normalize("   "));
        assertNull(ServerAddress.normalize("abc"));
        assertNull(ServerAddress.normalize("192.168.1.5:abc"));
        assertNull(ServerAddress.normalize("192.168.1.5:99999"));
        assertNull(ServerAddress.normalize("192.168 .1.5"));
        assertNull(ServerAddress.normalize("ftp://192.168.1.5"));
    }

    @Test
    public void display_hidesHttpScheme() {
        assertEquals("192.168.1.5:5000", ServerAddress.display("http://192.168.1.5:5000"));
        assertEquals("https://a.b:5000", ServerAddress.display("https://a.b:5000"));
    }
}
