package com.martacotera.cobros.puertos.salida;

import com.martacotera.cobros.dominio.PaymentInfo;
import com.martacotera.cobros.dominio.QrImage;
import java.util.Optional;

public interface PaymentInfoRepositoryPort {

    PaymentInfo find();

    void save(PaymentInfo info);

    Optional<QrImage> findQr();

    /** @param image nulo para quitarlo */
    void saveQr(QrImage image);
}
