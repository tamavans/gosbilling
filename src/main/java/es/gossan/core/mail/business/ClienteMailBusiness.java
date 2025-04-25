package es.gossan.core.mail.business;

import java.io.Serializable;
import java.io.StringWriter;
import java.net.ConnectException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.gosbilling.clientes.cc.bean.FileDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.mail.internet.MimeMessage;

public class ClienteMailBusiness implements IClienteMailBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2949558799430203431L;

    private static final Logger logger = Logger.getLogger(ClienteMailBusiness.class);

    // private static final String TEMPLATE_MAIL = "es/gossan/gosbilling/mail/envio_factura_generico.vm";
    public static final String TEMPLATE_MAIL_ENVIO_ALARMA = "envio_alarma_generico.vm";
    public static final String TEMPLATE_MAIL_ENVIO_NOTIFICACION = "envio_notificacion_generico.vm";
    public static final String TEMPLATE_MAIL_ERROR_PROCESO_IMPAGADO = "envio_error_proceso_impagado.vm";
    public static final String TEMPLATE_MAIL_GESTOR_DOCUMENTAL = "envio_gestor_documental.vm";
    public static final String TEMPLATE_MAIL_NOTIFICACION_PAGO = "notificacion_pago.vm";
    public static final String TEMPLATE_MAIL_ENVIO_BUSCADOR = "envio_mail_buscador.vm";

    private static final Executor executor = Executors.newSingleThreadExecutor();
    private static boolean SEND_ASYNC = true;
    private static boolean SEND_SYNC = false;

    private IParamGSBusiness paramGSBusiness;
    private JavaMailSender clienteMailSender;
    private transient VelocityEngine velocityEngine;
    private String from;
    private String fromName;
    private String reply;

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

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
            if (paramMail != null) {
                from = paramMail.getValor();
            } else {
                from = "";
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
            if (paramMail != null) {
                fromName = paramMail.getValor();
            } else {
                fromName = "";
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
            if (paramMail != null) {
                reply = paramMail.getValor();
            } else {
                reply = from;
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

            clienteMailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    public void inicializarJavaMail(Map<String, String> configMail, Properties javaMailProperties) {
        try {
            JavaMailSenderImpl temp = new JavaMailSenderImpl();
            temp.setHost(configMail.get(Constantes.Mail.Config.HOST));
            temp.setPort(Integer.parseInt(configMail.get(Constantes.Mail.Config.PORT)));
            temp.setUsername(configMail.get(Constantes.Mail.Config.USER));
            temp.setPassword(configMail.get(Constantes.Mail.Config.PASS));
            if (configMail.containsKey(Constantes.Mail.Config.PROTOCOLO)) {
                temp.setProtocol(configMail.get(Constantes.Mail.Config.PROTOCOLO));
            } else {
                temp.setProtocol(configMail.get(Constantes.Mail.Config.STMP));
            }
            if (configMail.containsKey(Constantes.Mail.Config.DEFAULT_ENCODING)) {
                temp.setDefaultEncoding(configMail.get(Constantes.Mail.Config.DEFAULT_ENCODING));
            }

            if (javaMailProperties != null && !javaMailProperties.isEmpty()) {
                if (temp.getJavaMailProperties() == null) {
                    temp.setJavaMailProperties(javaMailProperties);
                } else {
                    temp.getJavaMailProperties().putAll(javaMailProperties);
                }
            }
            fromName = configMail.get(Constantes.Mail.Config.FROM_NAME);
            from = configMail.get(Constantes.Mail.Config.FROM);
            clienteMailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    @Override
    public void enviarAlarmas(final MailDTO dto, final Map<String, ?> params) throws MailBusinessException {
        if (dto != null) {
            try {
                ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_ALARMA);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    dto.setTemplate(p.getValor());
                } else {
                    dto.setTemplate(TEMPLATE_MAIL_ENVIO_ALARMA);
                }
            } catch (Exception ex) {
                throw new MailBusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }

            sendMail(dto, params, null);
        }
    }

    @Override
    public void sendMailAsync(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException {
        this.sendMail(dto, params, null, fromName, from, SEND_ASYNC, attachements);
    }

    @Override
    public void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailBusinessException {
        this.sendMail(dto, params, null, fromName, from, SEND_SYNC, attachements);
    }

    @Override
    public void sendMail(final MailDTO dto, final Map<String, ?> params, FileDTO plantillaUsuario, final AttachementDTO... attachements)
            throws MailBusinessException {
        this.sendMail(dto, params, plantillaUsuario, fromName, from, SEND_SYNC, attachements);
    }

    public void sendMail(final MailDTO dto, final Map<String, ?> params, final String fname, final String frommail,
            final AttachementDTO... attachements) throws MailBusinessException {
        this.sendMail(dto, params, null, fname, frommail, SEND_SYNC, attachements);
    }

    // fromName --> fname
    // fromail --> from
    private void sendMail(final MailDTO dto, final Map<String, ?> params, FileDTO plantillaUsuario, final String fname, final String frommail,
            boolean sendInBackground, final AttachementDTO... attachements) throws MailBusinessException {
        if (dto == null || StringUtils.isEmpty(dto.getTemplate())) {
            throw new MailBusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            if ((dto.getMails() != null && !dto.getMails().isEmpty()) || (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                    || (dto.getCcmails() != null && !dto.getCcmails().isEmpty())) {
                MimeMessagePreparator preparator = new MimeMessagePreparator() {
                    public void prepare(MimeMessage mimeMessage) throws Exception {
                        Map<String, Object> model = new HashMap<String, Object>();
                        MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setSubject(dto.getSubject());
                        if (StringUtils.isBlank(dto.getFrom())) {
                            if (StringUtils.isBlank(fname)) {
                                message.setFrom(frommail);
                            } else {
                                message.setFrom(frommail, fname);
                            }
                        } else {
                            if (!StringUtils.isBlank(dto.getFromName())) {
                                message.setFrom(dto.getFrom(), dto.getFromName());
                            } else {
                                message.setFrom(dto.getFrom());
                            }
                        }

                        if (StringUtils.isBlank(dto.getReply())) {
                            message.setReplyTo(reply);
                        } else {
                            if (!StringUtils.isBlank(dto.getReplyName())) {
                                message.setFrom(dto.getReply(), dto.getReplyName());
                            } else {
                                message.setFrom(dto.getReply());
                            }
                        }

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
                        if (dto.getMails() != null && !dto.getMails().isEmpty())
                            message.setTo(dto.getMails().toArray(new String[dto.getMails().size()]));
                        if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                            message.setCc(dto.getCcmails().toArray(new String[dto.getCcmails().size()]));
                        if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                            message.setBcc(dto.getBccmails().toArray(new String[dto.getBccmails().size()]));

                        if (params != null) {
                            for (Entry<String, ?> entryValue : params.entrySet()) {
                                model.put(entryValue.getKey(), entryValue.getValue());
                            }
                        }

                        // Generar el correo a partir de la plantilla.
                        String text;
                        if (plantillaUsuario != null && plantillaUsuario.getData() != null && plantillaUsuario.getData().length > 0) {
                            StringWriter writer = new StringWriter();

                            velocityEngine.evaluate(new VelocityContext(model), writer, plantillaUsuario.getName(), new String(plantillaUsuario.getData()));

                            text = writer.toString();
                        } else {
                            text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, dto.getTemplate(), "UTF-8", model);
                        }

                        message.setText(text, true);
                    }
                };

                if (sendInBackground) {
                    submitBackground(dto, preparator);
                } else {
                    submit(dto, preparator);
                }
            }
        } catch (Throwable ex) {
            throw new MailBusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    private void submit(final MailDTO dto, MimeMessagePreparator preparator) {
        logger.debug("Enviando mail...");

        try {
            this.clienteMailSender.send(preparator);
            if (dto.getMails() != null && !dto.getMails().isEmpty())
                logger.debug("Mail enviado: " + dto.getMails().toString());
            if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                logger.debug("Mail CC enviado: " + dto.getCcmails().toString());
            if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                logger.debug("Mail BCC enviado: " + dto.getBccmails().toString());
        } catch (MailException me) {
            if (me.getRootCause() instanceof ConnectException) {
                logger.info("reintento de envio...");
                clienteMailSender.send(preparator);
                logger.debug("Mail enviado: " + dto.getMails().toString());
            } else {
                throw me;
            }
        }
    }

    private void submitBackground(final MailDTO dto, MimeMessagePreparator preparator) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                submit(dto, preparator);
            }
        });
    }

    /**
     * @return the clienteMailSender
     */
    public JavaMailSender getClienteMailSender() {
        return clienteMailSender;
    }

    /**
     * @param clienteMailSender
     *            the clienteMailSender to set
     */
    public void setClienteMailSender(JavaMailSender clienteMailSender) {
        this.clienteMailSender = clienteMailSender;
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

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
