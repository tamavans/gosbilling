package es.gossan.gosbilling.comunicaciones.procesos;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

/*
 * La idea es unificar el envío de las alarmas  a través de EnvioAlarmasRADE
 *
 */
@Deprecated
public class EnvioAlarmaProceso extends Thread implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1553871500908854566L;
    private static Logger logger = Logger.getLogger(EnvioAlarmaProceso.class);
    public static final String TOKEN = "eap_token";

    private IAlarmasRABusiness alarmasRABusiness;
    // private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IMailBusiness mailBusiness;
    private ISMSFacade smsFacade;
    private IParamGSBusiness paramGSBusiness;
    private List<AlarmasRADTO> alarmasSeleccionadas;
    private Map<String, Object> context;

    private String mailNotificacion = null;

    public EnvioAlarmaProceso(Map<String, Object> applicationContext) {
        this.context = applicationContext;
        if (ContextLoader.getCurrentWebApplicationContext() != null) {
            mailBusiness = (IMailBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.MAIL_BUSINESS);
            alarmasRABusiness = (IAlarmasRABusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.ALARMAS_BUSINESS);
            // abonadoArticuloCCBusiness = (IAbonadoArticuloCCBusiness) ContextLoader.getCurrentWebApplicationContext().getBean(
            // "abonadoArticuloCCBusiness");
            clienteMailBusiness = (IClienteMailBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.MAIL_CLIENTE_BUSINESS);
            paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
            smsFacade = (ISMSFacade) ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.SMS_FACADE);
        }

    }

    @Override
    public void run() {
        List<AlarmasRADTO> list = null;
        StringBuilder smsError = new StringBuilder();
        boolean error = false;
        ParamGSDTO parametro = null;
        String empresa = "";
        long contador = 0; // cuenta el numero de alarmas enviadas con exito

        try {
            try {
                parametro = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                if (parametro != null && !StringUtils.isBlank(parametro.getValor())) {
                    empresa = parametro.getValor();
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }

            try {
                AlarmasRADTO filtro = new AlarmasRADTO();
                if (alarmasSeleccionadas != null && !alarmasSeleccionadas.isEmpty()) {
                    filtro.setAlarmasSeleccionadas(alarmasSeleccionadas);
                }
                list = alarmasRABusiness.obtenerAlamarmas4ProcesoEnvio(filtro);
                filtro = null;
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                error = true;
                smsError.append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_SMS_ALARMAS));
            }

            if (list != null && !list.isEmpty()) {
                smsError.append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_ERROR_SMS_ALARMAS));
                boolean fail = false;
                MailDTO mdto = null;
                for (AlarmasRADTO alarma : list) {
                    try {
                        fail = false;
                        if (alarma.getBoolEjecutadoEnum() == null || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.SIN_PROCESAR
                                || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.COMUNICACION_DEVOLUCIONES) {

                            if (!StringUtils.isBlank(alarma.getTxtDirmail())) {
                                if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), "mailto:")) {
                                    String[] mails = StringUtils.split(StringUtils.replace(StringUtils.substring(alarma.getTxtDirmail(), 7),
                                            EmailValidator.MAIL_TOKEN_COMA, EmailValidator.MAIL_TOKEN_PTCOMA), EmailValidator.MAIL_TOKEN_PTCOMA);
                                    if (mails != null && mails.length > 0) {
                                        Map<String, String> param = new HashMap<String, String>();
                                        param.put(Constantes.Mail.Body.Alarmas.EMPRESA, empresa);
                                        param.put(Constantes.Mail.Body.Alarmas.SUBJECT_MAIL,
                                                StringUtils.isBlank(alarma.getTxtSubject()) ? StringUtils.EMPTY : alarma.getTxtSubject());
                                        param.put(Constantes.Mail.Body.Alarmas.BODY_MAIL,
                                                StringUtils.isBlank(alarma.getTxtTexto()) ? StringUtils.EMPTY : alarma.getTxtTexto());
                                        mdto = new MailDTO();
                                        mdto.setSubject(alarma.getTxtSubject());
                                        mdto.setMails(Arrays.asList(mails));
                                        clienteMailBusiness.enviarAlarmas(mdto, param);
                                        contador++;
                                    }
                                } else {
                                    if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), "smsto:")) {
                                        String[] sms = StringUtils
                                                .split(StringUtils.substring(StringUtils.replace(alarma.getTxtDirmail(), ";", ","), 6), ",");
                                        if (sms != null && sms.length > 0) {
                                            SMSDTO ele = new SMSDTO();
                                            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COM_SMS_CERTIFICADO);
                                            ele.setCertificado(
                                                    param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor()));
                                            param = null;
                                            for (String item : sms) {
                                                ele.setDestinatario(item);
                                                ele.setMensaje(alarma.getTxtSubject());
                                                smsFacade.enviar(ele);
                                                contador++;
                                            }
                                        }
                                    } else {
                                        error = true;
                                        smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                                        fail = true;
                                    }
                                }

                            } else {
                                error = true;
                                smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                                fail = true;
                            }

                            if (!fail) {
                                alarmasRABusiness.updateProcesoEnvioAlarmaCliente(alarma);
                            }

                        }
                        // Proceso antiguo para alarmas de red.
                        // else {
                        // alarmasRABusiness.updateProcesoEnvioAlarma(alarma);
                        // AbonadoArticuloCCDTO ab = new AbonadoArticuloCCDTO();
                        // ab.setCodUltimaAlarma(alarma.getId());
                        // abonadoArticuloCCBusiness.actualizarProcesoEnvio(ab);
                        // }

                    } catch (BusinessException | RuleException ex) {
                        error = true;
                        smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                        logger.error(ex.getMessage(), ex);
                    }

                }
            }

            String avisos = "";
            if (error) {
                int max = smsError.lastIndexOf(", ");
                if (max > 0) {
                    avisos = smsError.substring(0, max);
                } else {
                    avisos = smsError.toString();
                }
            }

            avisos = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_INFO_SMS_ALARMAS,
                    String.valueOf(contador)) + " <br />" + avisos;

            if (!StringUtils.isBlank(mailNotificacion)) {
                Map<String, String> params = new HashMap<String, String>();
                params.put("nombre_proceso",
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_NOMBER_PROCESO));
                params.put("detalle_proceso", avisos);
                try {
                    mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_proceso_finalizado.vm", "Gosbilling Proceso Envio Avisos",
                            Arrays.asList(mailNotificacion), params);
                } catch (MailBusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        } catch (Throwable th) {
            logger.error(th.getMessage(), th);
        } finally {
            context.put(TOKEN, Boolean.FALSE);
        }
    }

    /**
     * @return the alarmasSeleccionadas
     */
    public List<AlarmasRADTO> getAlarmasSeleccionadas() {
        return alarmasSeleccionadas;
    }

    /**
     * @param alarmasSeleccionadas
     *            the alarmasSeleccionadas to set
     */
    public void setAlarmasSeleccionadas(List<AlarmasRADTO> alarmasSeleccionadas) {
        this.alarmasSeleccionadas = alarmasSeleccionadas;
    }

    /**
     * @return the mailNotificacion
     */
    public String getMailNotificacion() {
        return mailNotificacion;
    }

    /**
     * @param mailNotificacion
     *            the mailNotificacion to set
     */
    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

}
