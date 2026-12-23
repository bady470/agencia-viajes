package com.martacotera.cobros.aplicacion;

import com.martacotera.cobros.dominio.PaymentInfo;
import com.martacotera.cobros.dominio.QrImage;
import com.martacotera.cobros.puertos.entrada.PaymentInfoPort;
import com.martacotera.cobros.puertos.salida.PaymentInfoRepositoryPort;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class PaymentInfoUseCase implements PaymentInfoPort {

    private final PaymentInfoRepositoryPort repository;

    public PaymentInfoUseCase(PaymentInfoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentInfo get() {
        return repository.find();
    }

    @Override
    public void change(PaymentInfo info) {
        repository.save(info);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QrImage> qr() {
        return repository.findQr();
    }

    @Override
    public void changeQr(QrImage image) {
        repository.saveQr(image);
    }

    @Override
    public void deleteQr() {
        repository.saveQr(null);
    }
}
