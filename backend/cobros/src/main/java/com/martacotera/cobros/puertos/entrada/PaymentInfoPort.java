package com.martacotera.cobros.puertos.entrada;

import com.martacotera.cobros.dominio.PaymentInfo;
import com.martacotera.cobros.dominio.QrImage;
import java.util.Optional;

public interface PaymentInfoPort {

    PaymentInfo get();

    void change(PaymentInfo info);

    Optional<QrImage> qr();

    void changeQr(QrImage image);

    void deleteQr();
}
