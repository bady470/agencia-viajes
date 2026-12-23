package com.martacotera.cobros.infraestructura.entrada.rest;

import com.martacotera.cobros.dominio.InvalidPaymentInfoException;
import com.martacotera.cobros.dominio.PaymentInfo;
import com.martacotera.cobros.dominio.QrImage;
import com.martacotera.cobros.puertos.entrada.PaymentInfoPort;
import java.util.Arrays;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Los clientes ven estos datos sin cuenta (public); solo el administrador los cambia. */
@RestController
@RequestMapping("/api/v1")
class PaymentInfoController {

    /** @param qrVersion nulo si no hay QR; cambia con la imagen, para que el navegador no muestre la vieja */
    record PaymentInfoResponse(String holder, String nequi, String key, String whatsapp, String qrVersion) {
    }

    record PaymentInfoRequest(String holder, String nequi, String key, String whatsapp) {
    }

    private final PaymentInfoPort payments;

    PaymentInfoController(PaymentInfoPort payments) {
        this.payments = payments;
    }

    @GetMapping("/public/payment-info")
    PaymentInfoResponse get() {
        PaymentInfo info = payments.get();
        String version = payments.qr().map(qr -> Integer.toHexString(Arrays.hashCode(qr.content()))).orElse(null);
        return new PaymentInfoResponse(info.holder(), info.nequi(), info.key(), info.whatsapp(), version);
    }

    @GetMapping("/public/payment-info/qr")
    ResponseEntity<byte[]> qr() {
        return payments.qr().map(qr -> ResponseEntity.ok().contentType(MediaType.parseMediaType(qr.contentType()))
            .cacheControl(CacheControl.noCache()).body(qr.content())).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/payment-info")
    PaymentInfoResponse change(@RequestBody PaymentInfoRequest r) {
        payments.change(new PaymentInfo(r.holder(), r.nequi(), r.key(), r.whatsapp()));
        return get();
    }

    @PutMapping("/payment-info/qr")
    PaymentInfoResponse changeQr(@RequestBody byte[] content) {
        payments.changeQr(QrImage.of(content));
        return get();
    }

    @DeleteMapping("/payment-info/qr")
    PaymentInfoResponse deleteQr() {
        payments.deleteQr();
        return get();
    }

    @ExceptionHandler
    ProblemDetail invalid(InvalidPaymentInfoException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setProperty("code", "INVALID_DATA");
        return problem;
    }
}
