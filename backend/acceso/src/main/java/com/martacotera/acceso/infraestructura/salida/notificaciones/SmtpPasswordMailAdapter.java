package com.martacotera.acceso.infraestructura.salida.notificaciones;

import com.martacotera.acceso.dominio.MailDeliveryException;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.puertos.salida.PasswordMailPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

public class SmtpPasswordMailAdapter implements PasswordMailPort {

    private static final Logger LOG = LoggerFactory.getLogger(SmtpPasswordMailAdapter.class);

    private final JavaMailSender sender;
    private final String from;
    private final String panelUrl;

    /** @param from remitente; vacio si todavia no se ha configurado el correo */
    public SmtpPasswordMailAdapter(JavaMailSender sender, String from, String panelUrl) {
        this.sender = sender;
        this.from = from;
        this.panelUrl = panelUrl;
    }

    @Override
    public void sendTemporaryPassword(UserAccount user, String password) {
        if (from == null || from.isBlank()) {
            throw new MailDeliveryException("El correo todavía no está configurado en el servidor.");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(user.email());
        message.setSubject("Tu acceso a Viajes Marta Cotera");
        message.setText(text(user, password, panelUrl));
        try {
            sender.send(message);
        } catch (MailException e) {
            LOG.error("No salio el correo de acceso del usuario {}", user.id(), e);
            throw new MailDeliveryException("No se pudo enviar el correo. Revisa la dirección e intenta de nuevo.");
        }
    }

    public static String text(UserAccount user, String password, String panelUrl) {
        return """
            Hola %s:

            Ya puedes entrar al panel de Viajes Marta Cotera.

            Página: %s
            Usuario: %s
            Contraseña temporal: %s

            Al entrar te vamos a pedir que escojas una contraseña nueva.
            Si no esperabas este correo, no hagas nada.
            """.formatted(user.name(), panelUrl, user.username(), password);
    }
}
