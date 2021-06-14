package es.gossan.gosbilling.sms.cc.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.sp.business.IMensajesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;
import es.gossan.gosbilling.sms.cc.business.ISMSFacade;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

public class EnvioSMSBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3790830720034408450L;

    private static final Logger logger = Logger.getLogger(EnvioSMSBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IParamGSBusiness paramGSBusiness;
    private IMensajesSPBusiness mensajesSPBusiness;
    private ISMSFacade smsFacade;

    private List<String> creditosBulk;
    private List<MensajesSPDTO> mensajes;
    private List<AlarmasRADTO> alarmas;
    private ClienteCCDTO cliente = null;
    private SMSDTO smsDTO = null;
    private MensajesSPDTO selectedSMS;
    private String telefono = null;

    @Override
    public void init() {

        cliente = processRequest();
        if (cliente != null && cliente.getId() != null) {
            try {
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
                                    if (phone.length() == 9
                                            && (phone.startsWith("6") || phone.startsWith("71") || phone.startsWith("72") || phone.startsWith("73") || phone
                                                    .startsWith("74"))) {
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
                                    if (phone.length() == 9
                                            && (phone.startsWith("6") || phone.startsWith("71") || phone.startsWith("72") || phone.startsWith("73") || phone
                                                    .startsWith("74"))) {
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
                filtro = null;
            } catch (BusinessException e) {
                // Error de sistema
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                // Error de usuario
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }

    }

    public void consultaEstado() {
        try {
            SMSDTO aux = smsFacade.consulta();
            if (aux != null) {
                creditosBulk = aux.getResultadoConsulta();
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de usuario
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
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

    public void onRowSelectMensajes(SelectEvent event) {
        MensajesSPDTO mensajes = null;
        if (event != null) {
            mensajes = (MensajesSPDTO) event.getObject();
            if (mensajes != null) {
                smsDTO.setMensaje(StringUtils.replace(
                        StringUtils.replace(StringUtils.replace(mensajes.getName(), "|userweb|", cliente.getTxtUsuarioWeb()), "|passweb|",
                                cliente.getTxtUsuarioWeb()), "|name|", cliente.getName()));
            }
        }
    }

    public void enviar(ActionEvent event) {
        if (smsDTO != null) {
            if (validarDTO()) {

                try {
                    // enviarSMSBulk();
                    smsFacade.enviar(smsDTO);
                    AlarmasRADTO alarma = new AlarmasRADTO();
                    alarma.setCodTipAlarma(1L);
                    alarma.setBoolEjecutado(9);
                    alarma.setCliente(cliente);
                    alarma.setNumCaducidad(9999999999l);
                    alarma.setImpAlarma(0d);
                    alarma.setTxtDirmail(smsDTO.getDestinatario());
                    alarma.setTxtSubject(smsDTO.getMensaje());
                    alarma.setNumIntentosSnmp(0l);
                    alarmasRABusiness.create(alarma);
                    alarmas.add(0, alarma);

                    smsDTO.setMensaje("");

                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_ENVIO, smsDTO.getDestinatario())));

                    SMSDTO aux = smsFacade.consulta();
                    if (aux != null) {
                        creditosBulk = aux.getResultadoConsulta();
                    }
                } catch (BusinessException e) {
                    // Error de sistema
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    // Error de usuario
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_ERROR_ENVIO)));
        }

    }

    //
    /**
     * @param validar
     * @return
     */
    private boolean validarDTO() {
        boolean validar = true;
        if (StringUtils.isBlank(smsDTO.getDestinatario())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_DESTINATARIO)));
        } else {

            if (smsDTO.getDestinatario().length() == 9
                    && (smsDTO.getDestinatario().startsWith("6") || smsDTO.getDestinatario().startsWith("71")
                            || smsDTO.getDestinatario().startsWith("72") || smsDTO.getDestinatario().startsWith("73") || smsDTO.getDestinatario()
                            .startsWith("74"))) {
                try {
                    Long.parseLong(smsDTO.getDestinatario());
                } catch (Exception ex) {
                    validar = false;
                }
            } else {
                validar = false;
            }

            if (!validar) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_NUM_DESTINATARIO)));
            }
        }

        if (StringUtils.isBlank(smsDTO.getCliente())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_CLIENTE)));
        }

        if (StringUtils.isBlank(smsDTO.getMensaje())) {
            validar = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_MENSAJE)));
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

    // /**
    // * @throws BusinessException
    // */
    // private void inicializarBulkSMS() throws BusinessException {
    // ParamGSDTO param = null;
    // String surl = "";
    //
    // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_URL_ENVIO);
    // bulkURLEnvio = null;
    // if (param != null && !StringUtils.isBlank(param.getValor())) {
    // bulkURLEnvio = param.getValor();
    // }
    //
    // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_URL_CONSULTA);
    // if (param != null && !StringUtils.isBlank(param.getValor())) {
    // BufferedReader rd = null;
    // try {
    // creditosBulk = new ArrayList<String>();
    //
    // // Send data : "http://bulksms.com.es:5567/eapi/user/get_credits/1/1.1"
    // surl = param.getValor() + "?";
    // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_USER);
    // bulksUser = param.getValor();
    // surl += "username=" + URLEncoder.encode(param.getValor(), "ISO-8859-1");
    //
    // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_PASSWD);
    // bulksPass = param.getValor();
    // surl += "&password=" + URLEncoder.encode(param.getValor(), "ISO-8859-1");
    //
    // /*
    // *
    // *
    // * OutputStreamWriter wr = null; BufferedReader rd = null; try { creditosBulk = new ArrayList<String>(); url = new
    // * URL(param.getValor());
    // *
    // * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_USER); bulksUser = param.getValor(); surl += "username=" +
    // * URLEncoder.encode(param.getValor(), "ISO-8859-1");
    // *
    // * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_PASSWD); bulksPass = param.getValor(); surl += "&password=" +
    // * URLEncoder.encode(param.getValor(), "ISO-8859-1");
    // *
    // * URLConnection conn1 = url.openConnection(); conn1.setDoOutput(true); wr = new OutputStreamWriter(conn1.getOutputStream());
    // * wr.write(surl); wr.flush();
    // *
    // * // Get the response rd = new BufferedReader(new InputStreamReader(conn1.getInputStream())); String line = null; while ((line =
    // * rd.readLine()) != null) { creditosBulk.add(line); } line = null; } catch (Exception ex) { throw new
    // * BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros"); } finally { if (wr != null) { try { wr.close();
    // * } catch (Exception ex) { logger.error(ex.getMessage(), ex); } try { rd.close(); } catch (Exception ex) {
    // * logger.error(ex.getMessage(), ex); } } }
    // */
    // HttpClient httpclient = new DefaultHttpClient();
    // // Prepare a request object
    // HttpGet httpget = new HttpGet(surl);
    //
    // // Execute the request
    // HttpResponse response = httpclient.execute(httpget);
    //
    // // Get hold of the response entity
    // HttpEntity entity = response.getEntity();
    //
    // // If the response does not enclose an entity, there is no need
    // // to worry about connection release
    // if (entity != null) {
    // rd = new BufferedReader(new InputStreamReader(entity.getContent()));
    // String linea = null;
    // while ((linea = rd.readLine()) != null) {
    // creditosBulk.add(linea);
    // }
    // linea = null;
    // }
    // } catch (Exception ex) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
    // } finally {
    // if (rd != null) {
    // try {
    // rd.close();
    // } catch (Exception ex) {
    // logger.error(ex.getMessage(), ex);
    // }
    // }
    // }
    // }
    // }
    /**
     * // * @throws BusinessException //
     */
    // private void enviarSMSBulk() throws BusinessException {
    // BufferedReader rd = null;
    // OutputStreamWriter wr = null;
    // try {
    //
    // String data = "";
    //
    // /*
    // * If your firewall blocks access to port 5567, you can fall back to port 80: URL url = new
    // * URL("http://bulksms.com.es/eapi/submission/send_sms/2/2.0"); (See FAQ for more details.)
    // */
    // data = bulkURLEnvio + "?";
    // /*
    // * Note the suggested encoding for certain parameters, notably the username, password and especially the message. ISO-8859-1 is
    // * essentially the character set that we use for message bodies, with a few exceptions for e.g. Greek characters. For a full list, see:
    // * http://bulksms.com.es/docs/eapi/submission/character_encoding/
    // */
    // data += "username=" + URLEncoder.encode(bulksUser, "ISO-8859-1");
    // data += "&password=" + URLEncoder.encode(bulksPass, "ISO-8859-1");
    // data += "&message=" + URLEncoder.encode(smsDTO.getMensaje(), "ISO-8859-1");
    // data += "&want_report=1&routing_group=2";
    // data += "&msisdn=34" + smsDTO.getDestinatario();
    //
    // HttpClient httpclient = new DefaultHttpClient();
    // // Prepare a request object
    // HttpGet httpget = new HttpGet(data);
    //
    // // Execute the request
    // HttpResponse response = httpclient.execute(httpget);
    //
    // // Get hold of the response entity
    // HttpEntity entity = response.getEntity();
    //
    // // If the response does not enclose an entity, there is no need
    // // to worry about connection release
    // if (entity != null) {
    // rd = new BufferedReader(new InputStreamReader(entity.getContent()));
    // String line;
    // logger.info("##### Envio: >>");
    // while ((line = rd.readLine()) != null) {
    // logger.info(line);
    // }
    // line = null;
    // }
    //
    // } catch (Exception ex) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
    // } finally {
    // if (rd != null) {
    // try {
    // rd.close();
    // } catch (IOException e) {
    // logger.warn(e.getMessage(), e);
    // }
    // }
    // if (wr != null) {
    // try {
    // wr.close();
    // } catch (Exception ex) {
    // logger.warn(ex.getMessage(), ex);
    // }
    // }
    // }
    // }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the alarmasRABusiness
     */
    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    /**
     * @param alarmasRABusiness
     *            the alarmasRABusiness to set
     */
    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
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

    /**
     * @return the mensajesSPBusiness
     */
    public IMensajesSPBusiness getMensajesSPBusiness() {
        return mensajesSPBusiness;
    }

    /**
     * @param mensajesSPBusiness
     *            the mensajesSPBusiness to set
     */
    public void setMensajesSPBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        this.mensajesSPBusiness = mensajesSPBusiness;
    }

    /**
     * @return the creditosBulk
     */
    public List<String> getCreditosBulk() {
        return creditosBulk;
    }

    /**
     * @param creditosBulk
     *            the creditosBulk to set
     */
    public void setCreditosBulk(List<String> creditosBulk) {
        this.creditosBulk = creditosBulk;
    }

    /**
     * @return the mensajes
     */
    public List<MensajesSPDTO> getMensajes() {
        return mensajes;
    }

    /**
     * @param mensajes
     *            the mensajes to set
     */
    public void setMensajes(List<MensajesSPDTO> mensajes) {
        this.mensajes = mensajes;
    }

    /**
     * @return the alarmas
     */
    public List<AlarmasRADTO> getAlarmas() {
        return alarmas;
    }

    /**
     * @param alarmas
     *            the alarmas to set
     */
    public void setAlarmas(List<AlarmasRADTO> alarmas) {
        this.alarmas = alarmas;
    }

    /**
     * @return the smsDTO
     */
    public SMSDTO getSmsDTO() {
        return smsDTO;
    }

    /**
     * @param smsDTO
     *            the smsDTO to set
     */
    public void setSmsDTO(SMSDTO smsDTO) {
        this.smsDTO = smsDTO;
    }

    /**
     * @return the selectedSMS
     */
    public MensajesSPDTO getSelectedSMS() {
        return selectedSMS;
    }

    /**
     * @param selectedSMS
     *            the selectedSMS to set
     */
    public void setSelectedSMS(MensajesSPDTO selectedSMS) {
        this.selectedSMS = selectedSMS;
    }

    /**
     * @return the smsFacade
     */
    public ISMSFacade getSmsFacade() {
        return smsFacade;
    }

    /**
     * @param smsFacade
     *            the smsFacade to set
     */
    public void setSmsFacade(ISMSFacade smsFacade) {
        this.smsFacade = smsFacade;
    }

}
