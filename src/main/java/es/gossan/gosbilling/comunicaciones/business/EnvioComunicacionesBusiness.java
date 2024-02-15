package es.gossan.gosbilling.comunicaciones.business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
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

public class EnvioComunicacionesBusiness implements IEnvioComunicacionesBusiness {

    private static final int DELAY_DEFAULT = 50;

    private static final String KEY_APPLICATION_LIST_ENVIO_COMUNICACIONES_LOG = "";
    private static final String KEY_APPLICATION_PERCENTAGE_SENT = "percentageSent";
    private static final String KEY_APPLICATION_STOP_SHIPPING = "stopShipping";
    private static final String KEY_APPLICATION_SENDING = "sending";

    private static final Logger logger = Logger.getLogger(EnvioComunicacionesBusiness.class);

    private int delay = DELAY_DEFAULT;

    private String applicationMapPreKey;

    private Map<String, Object> applicationMap;
    private Authentication authentication;

    private IMailBusiness mailBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ISMSFacade smsFacade;

    private List<List<AlarmasRADTO>> listAlarmasSeleccionadas = new ArrayList<>();
    private List<AlarmasRADTO> alarmasSeleccionadas;

    private String mailNotificacion = null;
    private int totalComunicaciones;
    private int keyLoop;
    private int alarmasEnviadas;

    public void init() {
        /*
         * Neceistamos almacenar la autentificación para establecerla al contexto de ejecución del hilo para que esté disponible en los business
         */
        authentication = SecurityContextHolder.getContext().getAuthentication();

        applicationMap = FacesContext.getCurrentInstance().getExternalContext().getApplicationMap();

        applicationMapPreKey = EnvioComunicacionesBusiness.class.getName() + "." + JSFUtils.instance.getUser().getSessionProfile() + ".";

        synchronized (EnvioComunicacionesBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING) == null) {
                applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
            }
        }
    }

    @Override
    public void send() throws BusinessException, RuleException {

        if (!sendingWait()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_PROCESO_EN_EJECUCION));
        }

        if (alarmasSeleccionadas == null || alarmasSeleccionadas.isEmpty()) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_SELECCIONE_AL_MENOS_UNA_COMUNICACION));
        }

        setStopShipping(false);
        setPercentageSent(0f);
        keyLoop = 0;
        alarmasEnviadas = 0;

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    setListEnvioComunicacionesLog(new ArrayList<>());

                    logger.info("#### Inicio del proceso de envío de comunicaciones #########");

                    String empresa = obtenerNombreEmpresa();
                    List<AlarmasRADTO> list = obtenerAlarmasParaProcesoEnvio();

                    if (list != null && !list.isEmpty())
                        enviarAlarmas(list, empresa);

                    if (!StringUtils.isBlank(mailNotificacion))
                        enviarAvisosPorMail();

                    logger.info("#### Fin del proceso de envío de comunicaciones #########");
                    logger.info(String.format(">>>> Total comunicaciones: [%s]", totalComunicaciones));
                    logger.info(String.format(">>>> Alarmas enviadas: [%s]", alarmasEnviadas));
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    sendingSignal();
                    setStopShipping(false);
                    setAlarmasSeleccionadas(new ArrayList<>());
                }
            }
        }).start();
    }

    private String obtenerNombreEmpresa() {
        String empresa = "";

        try {
            ParamGSDTO parametro = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
            if (parametro != null && !StringUtils.isBlank(parametro.getValor())) {
                empresa = parametro.getValor();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            getListEnvioComunicacionesLog().add(new EnvioComunicacionesLogDTO(null, null, e.getMessage()));
        }

        return empresa;
    }

    private List<AlarmasRADTO> obtenerAlarmasParaProcesoEnvio() throws BusinessException {

        List<AlarmasRADTO> list = new ArrayList<>();

        try {
            int partitionSize = 500;
            totalComunicaciones = alarmasSeleccionadas.size();

            if (totalComunicaciones <= partitionSize) {
                listAlarmasSeleccionadas.add(alarmasSeleccionadas);
            } else {
                for (int i = 0; i < totalComunicaciones; i += partitionSize) {
                    int partition = Math.min(i + partitionSize, totalComunicaciones);
                    List<AlarmasRADTO> subList = alarmasSeleccionadas.subList(i, partition);
                    list.addAll(subList);
                }
            }

            for (List<AlarmasRADTO> alarmas : listAlarmasSeleccionadas) {

                AlarmasRADTO filtro = new AlarmasRADTO();
                filtro.setAlarmasSeleccionadas(alarmas);

                if (list == null || list.isEmpty()) {
                    list = alarmasRABusiness.obtenerAlamarmas4ProcesoEnvio(filtro);
                } else {
                    list.addAll(alarmasRABusiness.obtenerAlamarmas4ProcesoEnvio(filtro));
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            getListEnvioComunicacionesLog().add(new EnvioComunicacionesLogDTO(null, null,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_SMS_ALARMAS)));
        }
        return list;
    }

    private void enviarAlarmas(List<AlarmasRADTO> list, String empresa) {

        for (AlarmasRADTO alarma : list) {

            if (isStopShipping()) {
                break;
            }

            try {

                if (alarma.getBoolEjecutadoEnum() == null || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.SIN_PROCESAR
                        || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.COMUNICACION_DEVOLUCIONES) {

                    if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), "mailto:")) {
                        enviarAlarmaPorMail(empresa, alarma);
                        alarmasRABusiness.updateProcesoEnvioAlarmaCliente(alarma);
                    } else if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), "smsto:")) {
                        enviarAlarmaPorSMS(alarma);
                        alarmasRABusiness.updateProcesoEnvioAlarmaCliente(alarma);
                    } else {
                        logger.error(UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_FALTA_DESTINATARIO_ALERTA), null);
                        getListEnvioComunicacionesLog()
                                .add(new EnvioComunicacionesLogDTO(alarma.getId(), alarma.getCliente().getId(), UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_FALTA_DESTINATARIO_ALERTA)));
                    }
                }

            } catch (BusinessException | MailBusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
                getListEnvioComunicacionesLog().add(new EnvioComunicacionesLogDTO(alarma.getId(), alarma.getCliente().getId(), e.getMessage()));
            }

            UtilsEnum.instance.sleep(delay);
            keyLoop++;
            float percentageSent = (keyLoop) * 100f / totalComunicaciones;
            setPercentageSent(percentageSent);
        }
    }

    private void enviarAlarmaPorMail(String empresa, AlarmasRADTO alarma) throws MailBusinessException {
        MailDTO mdto;
        String[] mails = StringUtils.split(StringUtils.replace(StringUtils.substring(alarma.getTxtDirmail(), 7), EmailValidator.MAIL_TOKEN_COMA,
                EmailValidator.MAIL_TOKEN_PTCOMA), EmailValidator.MAIL_TOKEN_PTCOMA);
        if (mails != null && mails.length > 0) {
            Map<String, String> param = new HashMap<>();
            param.put(Constantes.Mail.Body.Alarmas.EMPRESA, empresa);
            param.put(Constantes.Mail.Body.Alarmas.SUBJECT_MAIL,
                    StringUtils.isBlank(alarma.getTxtSubject()) ? StringUtils.EMPTY : alarma.getTxtSubject());
            param.put(Constantes.Mail.Body.Alarmas.BODY_MAIL, StringUtils.isBlank(alarma.getTxtTexto()) ? StringUtils.EMPTY : alarma.getTxtTexto());
            mdto = new MailDTO();
            mdto.setSubject(alarma.getTxtSubject());
            mdto.setMails(Arrays.asList(mails));
            clienteMailBusiness.enviarAlarmas(mdto, param);
            alarmasEnviadas++;
        }
    }

    private void enviarAlarmaPorSMS(AlarmasRADTO alarma) throws BusinessException, RuleException {
        String[] sms = StringUtils.split(StringUtils.substring(StringUtils.replace(alarma.getTxtDirmail(), ";", ","), 6), ",");
        if (sms != null && sms.length > 0) {
            SMSDTO ele = new SMSDTO();
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COM_SMS_CERTIFICADO);
            ele.setCertificado(param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor()));
            for (String item : sms) {
                ele.setDestinatario(item);
                ele.setMensaje(alarma.getTxtSubject());
                smsFacade.enviar(ele);
                alarmasEnviadas++;
            }
        }
    }

    private void enviarAvisosPorMail() {

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    Map<String, String> mapMail = new HashMap<>();
                    StringBuilder sbuild = new StringBuilder();
                    sbuild.append(String.format("<br/> [%s] <br />", UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_INFO_SMS_ALARMAS, String.valueOf(alarmasEnviadas))));
                    if (getListEnvioComunicacionesLog() != null && !getListEnvioComunicacionesLog().isEmpty()) {
                        sbuild.append(String.format("<br/> [%s]: <br />",
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_ERROR_SMS_ALARMAS)));
                        for (EnvioComunicacionesLogDTO error : getListEnvioComunicacionesLog()) {
                            sbuild.append(String.format(">>>> [%s: %s] [ %s: %s] [%s: %s] <br />",
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ERROR_COD_ALARMA),
                                    error.getCodAlarma(),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ERROR_COD_CLIENTE),
                                    error.getCodCliente(),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ERROR_DETALLE),
                                    error.getErrorDetail()));
                        }
                    } else {
                        sbuild.append(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_PROCESO_FINALIZADO_SIN_ERRORES));
                    }
                    mapMail.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_RESUMEN), sbuild.toString());

                    mapMail.put(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_PROCESO),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GOSBILLING_ENVIO_AVISOS));
                    mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm",
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_PROCESO_FINALIZADO),
                            Arrays.asList(UtilsEnum.instance.tokenizer(mailNotificacion)), mapMail, (AttachementDTO[]) null);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }).start();
    }

    public List<AlarmasRADTO> getAlarmasSeleccionadas() {
        return alarmasSeleccionadas;
    }

    @Override
    public void setAlarmasSeleccionadas(List<AlarmasRADTO> alarmasSeleccionadas) {
        this.alarmasSeleccionadas = alarmasSeleccionadas;
    }

    public String getMailNotificacion() {
        return mailNotificacion;
    }

    @Override
    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

    // Si no está el proceso en ejecución, permite la ejecución
    private boolean sendingWait() {
        synchronized (EnvioComunicacionesBusiness.class) {
            if (!isSending()) {
                applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, true);
                return true;
            } else {
                return false;
            }
        }
    }

    private void sendingSignal() {
        synchronized (EnvioComunicacionesBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
        }
    }

    @Override
    public boolean isSending() {
        return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_SENDING);
    }

    @Override
    public void stopShipping() {
        synchronized (EnvioComunicacionesBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, true);
        }
    }

    private void setStopShipping(boolean stopShipping) {
        synchronized (EnvioComunicacionesBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, stopShipping);
        }
    }

    private boolean isStopShipping() {
        if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING) == null) {
            return false;
        }

        return (boolean) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING);
    }

    @Override
    public float getPercentageSent() {
        synchronized (EnvioComunicacionesBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT) == null) {
                return 0;
            } else {
                return (Float) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT);
            }
        }
    }

    private void setPercentageSent(float percentageSent) {
        synchronized (EnvioComunicacionesBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT, percentageSent);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EnvioComunicacionesLogDTO> getListEnvioComunicacionesLog() {
        synchronized (EnvioComunicacionesBusiness.class) {
            if (applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_ENVIO_COMUNICACIONES_LOG) == null) {
                return new ArrayList<>();
            } else {
                return (List<EnvioComunicacionesLogDTO>) applicationMap.get(applicationMapPreKey + KEY_APPLICATION_LIST_ENVIO_COMUNICACIONES_LOG);
            }
        }
    }

    private void setListEnvioComunicacionesLog(List<EnvioComunicacionesLogDTO> listEnvioComunicacionesLog) {
        synchronized (EnvioComunicacionesBusiness.class) {
            applicationMap.put(applicationMapPreKey + KEY_APPLICATION_LIST_ENVIO_COMUNICACIONES_LOG, listEnvioComunicacionesLog);
        }
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setSmsFacade(ISMSFacade smsFacade) {
        this.smsFacade = smsFacade;
    }

}
