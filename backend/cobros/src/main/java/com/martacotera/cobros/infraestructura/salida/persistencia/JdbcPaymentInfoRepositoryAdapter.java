package com.martacotera.cobros.infraestructura.salida.persistencia;

import com.martacotera.cobros.dominio.PaymentInfo;
import com.martacotera.cobros.dominio.QrImage;
import com.martacotera.cobros.puertos.salida.PaymentInfoRepositoryPort;
import java.sql.Types;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;

/** La tabla tiene una sola fila, que crea la migracion. */
public class JdbcPaymentInfoRepositoryAdapter implements PaymentInfoRepositoryPort {

    private final JdbcClient jdbc;

    public JdbcPaymentInfoRepositoryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public PaymentInfo find() {
        return jdbc.sql("SELECT titular, nequi, llave, whatsapp FROM cobros.tbl_datos_de_pago")
            .query((rs, row) -> new PaymentInfo(rs.getString("titular"), rs.getString("nequi"),
                rs.getString("llave"), rs.getString("whatsapp"))).single();
    }

    @Override
    public void save(PaymentInfo info) {
        jdbc.sql("""
                UPDATE cobros.tbl_datos_de_pago
                   SET titular = :holder, nequi = :nequi, llave = :key, whatsapp = :whatsapp""")
            .param("holder", info.holder()).param("nequi", info.nequi()).param("key", info.key())
            .param("whatsapp", info.whatsapp()).update();
    }

    @Override
    public Optional<QrImage> findQr() {
        return jdbc.sql("SELECT qr_tipo, qr FROM cobros.tbl_datos_de_pago WHERE qr IS NOT NULL")
            .query((rs, row) -> new QrImage(rs.getString("qr_tipo"), rs.getBytes("qr"))).optional();
    }

    @Override
    public void saveQr(QrImage image) {
        jdbc.sql("UPDATE cobros.tbl_datos_de_pago SET qr_tipo = :type, qr = :content")
            .param("type", image == null ? null : image.contentType(), Types.VARCHAR)
            .param("content", image == null ? null : image.content(), Types.BINARY).update();
    }
}
