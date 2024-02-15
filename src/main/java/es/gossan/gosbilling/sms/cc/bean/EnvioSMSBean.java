package es.gossan.gosbilling.sms.cc.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.sp.business.IMensajesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class EnvioSMSBean extends BasicBean {

    private static final long serialVersionUID = -3790830720034408450L;

    private static final Logger logger = Logger.getLogger(EnvioSMSBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IMensajesSPBusiness mensajesSPBusiness;
    private transient ISMSFacade smsFacade;

    private List<String> creditos;
    private List<MensajesSPDTO> mensajes;
    private List<AlarmasRADTO> alarmas;
    private ClienteCCDTO cliente = null;
    private SMSDTO smsDTO = null;
    private MensajesSPDTO selectedSMS;
    private String telefono = null;

    @Override
    public void init() {
        try {
            cliente = processRequest();
            if (cliente != null && cliente.getId() != null) {

                smsDTO = new SMSDTO();
                cliente = clienteCCBusiness.findById(cliente);

                if (StringUtils.isBlank(telefono) || !UtilsEnum.instance.esTelefono(telefono)) {
                    if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
                        String[] numtelef = StringUtils.split(StringUtils.replace(cliente.getTxtNumtelf1(), ",", ";"), ";");
                        for (String phone : numtelef) {
                            if (!StringUtils.isBlank(phone)) {
                                try {
                                    phone = phone.replaceAll("\\p{Punct}", "");
                                    Long.parseLong(phone);
                                    if (phone.length() == 9 && (phone.startsWith("6") || phone.startsWith("71") || phone.startsWith("72")
                                            || phone.startsWith("73") || phone.startsWith("74"))) {
                                        smsDTO.setDestinatario(phone);
                                        break;
                                    }
                                } catch (Exception ex) {
                                }
                            }
                        }
                    }

                    if (StringUtils.isBlank(smsDTO.getDestinatario()) && !StringUtils.isBlank(cliente.getTxtNumtelf2())) {
                        String[] numtelef = StringUtils.split(StringUtils.replace(cliente.getTxtNumtelf2(), ",", ";"), ";");
                        for (String phone : numtelef) {
                            if (!StringUtils.isBlank(phone)) {
                                try {
                                    phone = phone.replaceAll("\\p{Punct}", "");
                                    Long.parseLong(phone);
                                    if (phone.length() == 9 && (phone.startsWith("6") || phone.startsWith("71") || phone.startsWith("72")
                                            || phone.startsWith("73") || phone.startsWith("74"))) {
                                        smsDTO.setDestinatario(phone);
                                        break;
                                    }
                                } catch (Exception ex) {
                                }
                            }
                        }
                    }
                } else {
                    smsDTO.setDestinatario(telefono);
                }

                String nombre = "";
                if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                    nombre = cliente.getTxtNombre();
                }

                if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                    nombre += " " + cliente.getTxtApellido();
                }

                if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                    nombre += " " + cliente.getTxtLastApellido();
                }

                smsDTO.setCliente(nombre.trim()); // quitar espacios en blancos de fuera ; evitar if

                mensajes = mensajesSPBusiness.findAll(null);

                AlarmasRADTO filtro = new AlarmasRADTO();
                filtro.setCliente(cliente);
                alarmas = alarmasRABusiness.obtenerAlarmasSMS(filtro);
            }
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    public void consultaEstado() {
        try {
            SMSDTO aux = smsFacade.consulta();
            if (aux != null) {
                creditos = aux.getResultadoConsulta();
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private ClienteCCDTO processRequest() {
        ClienteCCDTO dto = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        if (!StringUtils.isBlank(sid)) {
            dto = new ClienteCCDTO();
            try {
                dto.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
                dto = null;
            }
        }

        telefono = JSFUtils.instance.getParameter(AttributeEnum.TELEFONO.name().toLowerCase());

        return dto;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void onRowSelectMensajes(SelectEvent<Object> event) {
        MensajesSPDTO mensaje = null;
        if (event != null) {
            mensaje = (MensajesSPDTO) event.getObject();
            if (mensaje != null) {
                smsDTO.setMensaje(
                        StringUtils.replace(StringUtils.replace(StringUtils.replace(mensaje.getName(), "|userweb|", cliente.getTxtUsuarioWeb()),
                                "|passweb|", cliente.getTxtUsuarioWeb()), "|name|", cliente.getName()));
            }
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void enviar(ActionEvent event) {
        try {
            if (smsDTO != null) {
                if (validarDTO()) {
                    smsFacade.enviar(smsDTO);
                    AlarmasRADTO alarma = new AlarmasRADTO();
                    alarma.setCodTipAlarma(1L);
                    alarma.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.ENVIO_SMS_CLIENTE);
                    alarma.setCliente(cliente);
                    alarma.setNumCaducidad(9999999999l);
                    alarma.setImpAlarma(0d);
                    alarma.setTxtDirmail(smsDTO.getDestinatario());
                    alarma.setTxtSubject(smsDTO.getMensaje());
                    alarma.setNumIntentosSnmp(0l);
                    alarmasRABusiness.create(alarma);
                    alarmas.add(0, alarma);

                    smsDTO.setMensaje("");

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_ENVIO, smsDTO.getDestinatario())));

                    SMSDTO aux = smsFacade.consulta();
                    if (aux != null) {
                        creditos = aux.getResultadoConsulta();
                    }
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_ERROR_ENVIO)));
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private boolean validarDTO() {
        boolean validar = true;
        if (StringUtils.isBlank(smsDTO.getDestinatario())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_DESTINATARIO)));
        } else {

            if (smsDTO.getDestinatario().length() == 9 && (smsDTO.getDestinatario().startsWith("6") || smsDTO.getDestinatario().startsWith("71")
                    || smsDTO.getDestinatario().startsWith("72") || smsDTO.getDestinatario().startsWith("73")
                    || smsDTO.getDestinatario().startsWith("74"))) {
                try {
                    Long.parseLong(smsDTO.getDestinatario());
                } catch (Exception ex) {
                    validar = false;
                }
            } else {
                validar = false;
            }

            if (!validar) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_NUM_DESTINATARIO)));
            }
        }

        if (StringUtils.isBlank(smsDTO.getCliente())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_CLIENTE)));
        }

        if (StringUtils.isBlank(smsDTO.getMensaje())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_MENSAJE)));
        }

        return validar;
    }

    public String volver() {
        if (cliente != null && cliente.getId() != null) {
            return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + cliente.getId();
        }
        return null;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setMensajesSPBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        this.mensajesSPBusiness = mensajesSPBusiness;
    }

    public List<String> getCreditos() {
        return creditos;
    }

    public void setCreditosBulk(List<String> creditos) {
        this.creditos = creditos;
    }

    public List<MensajesSPDTO> getMensajes() {
        return mensajes;
    }

    public void setMensajes(List<MensajesSPDTO> mensajes) {
        this.mensajes = mensajes;
    }

    public List<AlarmasRADTO> getAlarmas() {
        return alarmas;
    }

    public void setAlarmas(List<AlarmasRADTO> alarmas) {
        this.alarmas = alarmas;
    }

    public SMSDTO getSmsDTO() {
        return smsDTO;
    }

    public void setSmsDTO(SMSDTO smsDTO) {
        this.smsDTO = smsDTO;
    }

    public MensajesSPDTO getSelectedSMS() {
        return selectedSMS;
    }

    public void setSelectedSMS(MensajesSPDTO selectedSMS) {
        this.selectedSMS = selectedSMS;
    }

    public ISMSFacade getSmsFacade() {
        return smsFacade;
    }

    public void setSmsFacade(ISMSFacade smsFacade) {
        this.smsFacade = smsFacade;
    }

}
