package com.martacotera.cobros.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class PaymentInfoTest {

    @Test
    void limpiaLosNumerosYExigeCelular() {
        PaymentInfo info = new PaymentInfo("Marta", "300 123 4567", "@marta", "322-525-2670");
        assertThat(info.nequi()).isEqualTo("3001234567");
        assertThat(info.whatsapp()).isEqualTo("3225252670");
        assertThatThrownBy(() -> new PaymentInfo("", "12345", "", "3225252670"))
            .isInstanceOf(InvalidPaymentInfoException.class);
        assertThatThrownBy(() -> new PaymentInfo("", "", "", "")).isInstanceOf(InvalidPaymentInfoException.class);
    }

    @Test
    void elQrSoloPuedeSerUnaImagen() {
        assertThat(QrImage.of(new byte[] {(byte) 0x89, 'P', 'N', 'G', 1}).contentType()).isEqualTo("image/png");
        assertThatThrownBy(() -> QrImage.of("<svg onload=alert(1)>".getBytes(StandardCharsets.UTF_8)))
            .isInstanceOf(InvalidPaymentInfoException.class);
        assertThatThrownBy(() -> QrImage.of(new byte[3 * 1024 * 1024]))
            .isInstanceOf(InvalidPaymentInfoException.class);
    }
}
