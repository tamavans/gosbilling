package es.gossan.core.mail.business;

import java.util.List;
import java.util.Map;

import org.springframework.mail.javamail.JavaMailSender;

import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.dto.AttachementDTO;

public interface IEnvioFacturasMailBusiness {

    public static final String TEMPLATE_MAIL_ENVIO_FACTURA = "envio_factura_generico.vm";

    void enviarFacturas(JavaMailSender mailSender, Map<String, String> mailConfig, final String template, final String subject,
            final List<String> mail, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException;

    void enviarMail(JavaMailSender mailSender, Map<String, String> mailConfig, final String template, final String subject, final List<String> mail,
            final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException;

}