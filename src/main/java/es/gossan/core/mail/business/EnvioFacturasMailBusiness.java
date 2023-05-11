package es.gossan.core.mail.business;

import java.io.Serializable;
import java.net.ConnectException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.activation.FileDataSource;
import javax.mail.internet.MimeMessage;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.ui.velocity.VelocityEngineUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;

public class EnvioFacturasMailBusiness implements Serializable, IEnvioFacturasMailBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2330772698636287133L;

    private static final Logger logger = Logger.getLogger(EnvioFacturasMailBusiness.class);

    private transient VelocityEngine velocityEngine;

    /*
     * (non-Javadoc)
     * 
     * @see es.gossan.core.mail.business.IEnvioFacturaMailBusiness#enviarFacturas(org.springframework.mail.javamail.JavaMailSender, java.lang.String,
     * java.lang.String, java.util.List, java.util.Map, es.gossan.core.mail.dto.AttachementDTO)
     */
    @Override
    public void enviarFacturas(JavaMailSender mailSender, Map<String, String> mailConfig, final String template, final String subject,
            final List<String> mail, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException {
        enviarMail(mailSender, mailConfig, template, subject, mail, params, attachements);
    }

    /*
     * (non-Javadoc)
     * 
     * @see es.gossan.core.mail.business.IEnvioFacturaMailBusiness#enviarMail(org.springframework.mail.javamail.JavaMailSender, java.lang.String,
     * java.lang.String, java.util.List, java.util.Map, es.gossan.core.mail.dto.AttachementDTO)
     */
    @Override
    public void enviarMail(JavaMailSender mailSender, final Map<String, String> mailConfig, final String template, final String subject,
            final List<String> mail, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException {
        if (mailSender == null || mail == null || mail.isEmpty() || StringUtils.isEmpty(template)) {
            throw new MailBusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            MimeMessagePreparator preparator = new MimeMessagePreparator() {
                public void prepare(MimeMessage mimeMessage) throws Exception {
                    Map<String, Object> model = new HashMap<>();
                    Map<String, FileDataSource> resources = new HashMap<>();
                    MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                    message.setSubject(subject);
                    if (mailConfig.containsKey(Constantes.Mail.Config.FROM)) {

                        if (mailConfig.containsKey(Constantes.Mail.Config.FROM_NAME)) {
                            String fromname = mailConfig.get(Constantes.Mail.Config.FROM_NAME);
                            if (!StringUtils.isBlank(fromname)) {
                                message.setFrom(mailConfig.get(Constantes.Mail.Config.FROM), fromname);
                            } else {
                                message.setFrom(mailConfig.get(Constantes.Mail.Config.FROM));
                            }
                        } else {
                            message.setFrom(mailConfig.get(Constantes.Mail.Config.FROM));
                        }
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "- no FROM -", false);
                    }

                    if (mailConfig.containsKey(Constantes.Mail.Config.REPLY)) {
                        String replyName = "";

                        if (mailConfig.containsKey(Constantes.Mail.Config.REPLY_NAME)) {
                            replyName = mailConfig.get(Constantes.Mail.Config.REPLY_NAME);
                        }
                        if (!StringUtils.isBlank(replyName)) {
                            message.setReplyTo(mailConfig.get(Constantes.Mail.Config.REPLY), replyName);
                        } else {
                            message.setReplyTo(mailConfig.get(Constantes.Mail.Config.REPLY));
                        }
                    }

                    if (attachements != null) {
                        for (AttachementDTO item : attachements) {
                            if (!StringUtils.isBlank(item.getName()) && item.getStream() != null) {
                                message.addAttachment(item.getName(), new ByteArrayResource(IOUtils.toByteArray(item.getStream())));
                            }
                        }
                    }

                    // Informamos los destinatarios
                    message.setTo(mail.toArray(new String[mail.size()]));

                    if (params != null) {
                        // Informamos los parametros
                        for (String key : params.keySet()) {
                            // Se guardan los parametros y los recursos para imagenes
                            if (!key.startsWith("inline-")) {
                                model.put(key, params.get(key));
                            } else {
                                resources.put(key.substring(7), new FileDataSource((String) params.get(key)));
                            }
                        }
                    }

                    // Generar el correo a partir de la plantilla.
                    String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, template, "UTF-8", model);
                    message.setText(text, true);

                    for (Entry<String, FileDataSource> pair : resources.entrySet()) {
                        message.addInline(pair.getKey(), pair.getValue());
                    }
                }
            };
            logger.debug("Enviando mail...");
            try {
                mailSender.send(preparator);
                logger.debug("Mail enviado: " + mail.toString());
            } catch (MailException me) {
                if (me.getRootCause() instanceof ConnectException) {
                    logger.info("reintento de envio...");
                    mailSender.send(preparator);
                    logger.debug("Mail enviado: " + mail.toString());
                } else {
                    throw me;
                }
            }
        } catch (Throwable ex) {
            throw new MailBusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the velocityEngine
     */
    public VelocityEngine getVelocityEngine() {
        return velocityEngine;
    }

    /**
     * @param velocityEngine
     *            the velocityEngine to set
     */
    public void setVelocityEngine(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }
}
