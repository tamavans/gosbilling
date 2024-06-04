package es.gossan.core.mail.business;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.context.FacesContext;
import jakarta.mail.internet.MimeMessage;

public class MailBusiness implements IMailBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1791309343284454953L;

    private static final String SALTO_LINEA = " <br />";

    private static final String SEPARADOR_TOKEN = "######--------------------------------------------######";

    private static final String PERFIL_BBDD = "perfil";

    private static final String FECHA_EX = "date";

    private static final String CLIENTE_ID = "cliente";

    private static final String VERSION = "appversion";

    private static final String PARAM_ERROR = "error";

    private static final String PARAM_MSG = "msg";

    private static final Logger logger = Logger.getLogger(MailBusiness.class);

    private static final SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME);

    public static final String TEMPLATE_MAIL_ERROR = "es/gossan/gosbilling/mail/seguimiento_interno.vm";
    public static final String TEMPLATE_PROCESO_FINALIZADO = "es/gossan/gosbilling/mail/notificacion_proceso_finalizado.vm";
    public static final String TEMPLATE_MAIL_ENVIO_BUSCADOR = "es/gossan/gosbilling/mail/envio_mail_buscador.vm";
    public static final String TEMPLATE_MAIL_ENVIO_BUSCADOR_NOTIFICACION = "es/gossan/gosbilling/mail/envio_mail_buscador_notificacion.vm";

    private IParamGSBusiness paramGSBusiness;
    private JavaMailSender mailSender;
    private transient VelocityEngine velocityEngine;
    private String from = null;

    public void init() {
        try {
            JavaMailSenderImpl temp = new JavaMailSenderImpl();

            ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);

            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                temp.setHost(paramMail.getValor());
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
            if (paramMail != null) {
                try {
                    temp.setPort(Integer.parseInt(paramMail.getValor()));
                } catch (Exception ex) {
                    logger.warn("Posible configuración incorrecta puerto mail");
                    temp.setPort(25);
                }
            } else {
                temp.setPort(25);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
            if (paramMail != null) {
                temp.setUsername(paramMail.getValor());
            } else {
                temp.setUsername(null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
            if (paramMail != null) {
                temp.setPassword(paramMail.getValor());
            } else {
                temp.setPassword(null);
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                temp.setProtocol(paramMail.getValor());
            } else {
                temp.setProtocol("smtp");
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_ERROR);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                from = paramMail.getValor();
            } else {
                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
                if (paramMail != null) {
                    from = paramMail.getValor();
                } else {
                    from = "";
                }
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_DEFAULT_ENCODING);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                temp.setDefaultEncoding(paramMail.getValor());
            }

            int i = 0;
            String key = null;
            do {
                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));

                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    if (temp.getJavaMailProperties() == null) {
                        temp.setJavaMailProperties(new Properties());
                    }
                    key = paramMail.getValor();

                    paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
                    if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                        temp.getJavaMailProperties().put(key, paramMail.getValor()); //
                    }
                }
                i++;
            } while (paramMail != null);
            key = null;

            mailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    @Override
    public void sendMail(final String template, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailBusinessException {
        sendMail(template, from, subject, mail, params, attachements);
    }

    @Override
    public void sendMail(final String template, final String mailFrom, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailBusinessException {
        if (mail == null || mail.isEmpty() || StringUtils.isEmpty(template)) {
            throw new MailBusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            MimeMessagePreparator preparator = new MimeMessagePreparator() {
                public void prepare(MimeMessage mimeMessage) throws Exception {
                    Map<String, Object> model = new HashMap<String, Object>();
                    MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                    message.setSubject(subject);
                    message.setFrom(mailFrom);

                    if (attachements != null) {
                        for (AttachementDTO item : attachements) {
                            if (!StringUtils.isBlank(item.getName()) && item.getStream() != null) {
                                // if (item.getStream().markSupported()) {
                                // item.getStream().reset();
                                // }
                                message.addAttachment(item.getName(), new ByteArrayResource(IOUtils.toByteArray(item.getStream())));
                            }
                        }
                    }

                    // Informamos los destinatarios
                    message.setTo(mail.toArray(new String[mail.size()]));

                    if (params != null) {
                        // Informamos los parametros
                        for (String key : params.keySet()) {
                            model.put(key, params.get(key));
                        }
                    }

                    // Generar el correo a partir de la plantilla.
                    String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, template, "UTF-8", model);
                    message.setText(text, true);
                }
            };
            this.mailSender.send(preparator);
        } catch (Throwable ex) {
            throw new MailBusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    public void sendMailError(final Throwable th) {

        if (ControlEnvioCorreo.instance.isOK()) {

            try {
                MimeMessagePreparator preparator = new MimeMessagePreparator() {
                    public void prepare(MimeMessage mimeMessage) throws Exception {
                        Map<String, Object> model = new HashMap<String, Object>();
                        MimeMessageHelper message = new MimeMessageHelper(mimeMessage, "UTF-8");
                        StringBuilder sbuild = new StringBuilder();
                        GosUserDTO user = JSFUtils.instance.getUser();

                        // for (StackTraceElement item : th.getStackTrace()) {
                        // sbuild.append(item.toString()).append(" <br />");
                        // }

                        volcarExcepcion(sbuild, th);

                        message.setSubject("******GBilling Incidencias ****");
                        message.setFrom(from);
                        message.setTo(StringUtils.split(GosSystemEnum.instance.value(GosSystemEnum.MAIL_ALERTA_ERROR), ","));

                        model.put(PARAM_MSG, th.getMessage());
                        String id = "VIEW ID: ";
                        if (FacesContext.getCurrentInstance() != null) {
                            id += FacesContext.getCurrentInstance().getViewRoot().getViewId() + "<br />";
                        } else {
                            id += " NO FACES CONTEXT <br />";
                        }
                        model.put(PARAM_ERROR, id + sbuild.toString());
                        model.put(CLIENTE_ID, GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID));
                        model.put(FECHA_EX, sdf.format(new Date()));
                        model.put(VERSION, GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID));
                        id = "";
                        if (user != null && user.getUsername() != null) {
                            id = user.getUsername() + " - ";
                        }
                        model.put(PERFIL_BBDD, id
                                + (user != null && user.getConnectionProfile() != null ? user.getConnectionProfile().name() : " -No hay usuario Logado- "));

                        String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, TEMPLATE_MAIL_ERROR, "UTF-8", model);
                        message.setText(text, true);
                    }
                };
                this.mailSender.send(preparator);
            } catch (Throwable ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    public void volcarExcepcion(StringBuilder sbuild, final Throwable th) {
        if (th != null) {
            sbuild.append(SEPARADOR_TOKEN).append(SALTO_LINEA).append(th.getMessage()).append(SALTO_LINEA).append(SEPARADOR_TOKEN).append(" <br/>");
            for (StackTraceElement item : th.getStackTrace()) {
                sbuild.append(item.toString()).append(SALTO_LINEA);
            }
            volcarExcepcion(sbuild, th.getCause());
        }
    }

    /**
     * @return the mailSender
     */
    public JavaMailSender getMailSender() {
        return mailSender;
    }

    /**
     * @param mailSender
     *            the mailSender to set
     */
    public void setMailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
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

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
