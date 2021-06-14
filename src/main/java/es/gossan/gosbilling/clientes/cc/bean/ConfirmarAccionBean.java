package es.gossan.gosbilling.clientes.cc.bean;

import java.io.BufferedInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.bean.EditarAbonadoBean;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.LleidaNetDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.sage.GSException;

public class ConfirmarAccionBean extends BasicBean {
    /**
     * 
     */
    private static final long serialVersionUID = 5208613861653115892L;

    public static final Logger logger = Logger.getLogger(ConfirmarAccionBean.class);

    public static final String ALTA_ABONADO = "0", ALTA_SAGE = "1", CONFIRMAR_VENTA = "3";
    // , CONFIRMAR_VENTA_ABONADO = "4"; , CONFIRMAR_ALTA_SAGE = "2";

    private ServiciosClienteSageBean serviciosClienteSage;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

    private String id;
    private String title;
    private String question;
    private String tipo;
    private String email;
    private String telefono;
    private Boolean botonSiVisible;
    private Boolean botonNoVisible;
    private ClienteCCDTO clienteDTO = null;

    @Override
    public void init() {
        id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        tipo = JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase());

        if (ALTA_ABONADO.equals(tipo)) {

            title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_ALTA_ABONADO_TITLE);
            question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_ALTA_ABONADO_QUESTION);
            botonSiVisible = true;
            botonNoVisible = true;

        } else {
            if (ALTA_SAGE.equals(tipo)) {

                title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_ALTA_SAGE_TITLE);
                question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_ALTA_SAGE_QUESTION);
                botonSiVisible = true;
                botonNoVisible = true;

            } else {
                if (CONFIRMAR_VENTA.equalsIgnoreCase(tipo)) {
                    title = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_CONFIRMAR_ALTA_TITLE);
                    question = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONFIRMAR_ACCION_CONFIRMAR_ALTA_QUESTION);
                    botonSiVisible = true;
                    botonNoVisible = true;
                    generarMensajeConfirmacion();
                }
            }
        }
    }

    public String actionYes() {
        String vOutcome = null;

        try {
            if (ALTA_ABONADO.equals(tipo)) {

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                vOutcome = StaticRed.EDITAR_ABONADO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ALTA.name().toLowerCase() + "=true"
                        + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id + StaticRed.AND
                        + AttributeEnum.GO.name().toLowerCase() + "=" + EditarAbonadoBean.GO_ALTA_ABONADO;

            } else {
                if (ALTA_SAGE.equals(tipo)) {

                    serviciosClienteSage.load(Long.parseLong(id));
                    serviciosClienteSage.alta();

                    /**
                     * Preguntamos si quiere dar de alta un abonado
                     */
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                    vOutcome = StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + id
                            + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=" + ALTA_ABONADO;

                } else {
                    if (CONFIRMAR_VENTA.equals(tipo)) {
                        if (!StringUtils.isBlank(email) && EmailValidator.getInstance().validarMail(email)
                                || !StringUtils.isBlank(telefono) && UtilsEnum.instance.esTelefonoMovil(telefono)) {

                            if (lanzarProcesoConfirmacion()) {

                                vOutcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT
                                        + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
                                vOutcome = null;
                            }
                        } else {
                            // Es obligatorio indicar mail o teléfono.
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIRMAR_VENTA_VALID_OBLIGATORIO, "")));
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
                            vOutcome = null;
                        }
                    }
                }
            }
        } catch (GSException e) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
            vOutcome = null;

            if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                for (String msg : e.getErrores())
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
            } else {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_SAGE.getCode())));
            }
        } catch (BusinessException e) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
            vOutcome = null;

            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
            vOutcome = null;

            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
            vOutcome = null;

            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return vOutcome;
    }

    public String actionNo() {
        String vOutcome = null;

        try {
            if (ALTA_ABONADO.equals(tipo)) {
                /**
                 * Redireccionamos al cliente
                 */
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                // select
                // vOutcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + id;
                if (clienteCCBusiness.clienteConPaqueteSeleccionado(new ClienteCCDTO(Long.parseLong(StringUtils.trim(id))))) {
                    vOutcome = StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + id
                            + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=" + CONFIRMAR_VENTA;
                } else {
                    vOutcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + id;
                }

            } else {
                if (ALTA_SAGE.equals(tipo)) {

                    /**
                     * Preguntamos si quiere dar de alta un abonado
                     */
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                    vOutcome = StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + id
                            + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=" + ALTA_ABONADO;

                } else {
                    if (CONFIRMAR_VENTA.equals(tipo)) {
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                        vOutcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + id;
                    } else {
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
                        vOutcome = null;
                    }
                }
            }
        } catch (Exception e) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
            vOutcome = null;

            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return vOutcome;
    }

    private void generarMensajeConfirmacion() {

        try {
            clienteDTO = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(StringUtils.trim(id))));

            if (!StringUtils.isBlank(clienteDTO.getTxtEmail())) {
                String[] aux = StringUtils.split(
                        StringUtils.replace(clienteDTO.getTxtEmail(), EmailValidator.MAIL_TOKEN_COMA, EmailValidator.MAIL_TOKEN_PTCOMA),
                        EmailValidator.MAIL_TOKEN_PTCOMA);
                if (aux != null && aux.length > 0)
                    email = aux[0];
            }

            if (StringUtils.isBlank(email)) {
                String[] aux = null;
                if (!StringUtils.isBlank(clienteDTO.getTxtNumtelf1()))
                    aux = StringUtils.split(
                            StringUtils.replace(clienteDTO.getTxtNumtelf1(), EmailValidator.MAIL_TOKEN_COMA, EmailValidator.MAIL_TOKEN_PTCOMA),
                            EmailValidator.MAIL_TOKEN_PTCOMA);
                else if (!StringUtils.isBlank(clienteDTO.getTxtNumtelf2()))
                    aux = StringUtils.split(
                            StringUtils.replace(clienteDTO.getTxtNumtelf2(), EmailValidator.MAIL_TOKEN_COMA, EmailValidator.MAIL_TOKEN_PTCOMA),
                            EmailValidator.MAIL_TOKEN_PTCOMA);

                if (aux != null && aux.length > 0) {
                    telefono = aux[0];
                }
            }

        } catch (Exception re) {
            logger.error(re.getMessage(), re);
        }

    }

    private boolean lanzarProcesoConfirmacion() {
        boolean scss = false;
        try {
            ParamGSDTO param = null;
            String locale = clienteCCBusiness.obtenerLocale(clienteDTO);

            GestionDocumentalCCDTO contrato = new GestionDocumentalCCDTO();
            contrato.setCodCliente(clienteDTO.getId());
            contrato.setTipo("VENTA_CONFIRMADA");
            contrato.setFecFichero(new Date());
            contrato.setName("CERTIFICADO.PDF");
            contrato.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValor());
            contrato = gestionDocumentalCCBusiness.create(contrato);

            LleidaNetDTO request = new LleidaNetDTO();
            request.setId_operacion(String.valueOf(contrato.getId()));
            if (!StringUtils.isBlank(email)) {
                request.setEmail(email);
            } else {
                request.setTelefono(telefono);
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_GRANOLLERS_VENTAS_CONTRATO.getKey() + locale);

            String keyPDF = new StringBuilder(param.getValor()).append("&Cod=").append(clienteDTO.getId()).append("&Sec=")
                    .append(clienteDTO.getCodSec()).toString();

            contrato = new GestionDocumentalCCDTO().setNameDoc(String.valueOf(contrato.getId()));
            contrato.setCodCliente(clienteDTO.getId());
            contrato.setTipo("VENTA_CONFIRMADA");
            contrato.setFecFichero(new Date());
            contrato.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValor());
            contrato.setBinFichero(descargarFichero(keyPDF));
            contrato = gestionDocumentalCCBusiness.create(contrato);
            // CLI_OPERACION_KEY_0 , CLI_OPERACION_VALUE_0

            request.setDocumento_pdf(URLEncoder.encode(Base64.getEncoder().encodeToString(contrato.getBinFichero()), "UTF-8"));
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CONFIRMAR_VENTA_TOKEN_LLEIDANET);
            request.setPk(param.getValor());
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CONFIRMAR_VENTA_URL_LLEIDANET);
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);

            String requestString = mapper.writeValueAsString(request);
            logger.info("CONFIRMAR_VENTA REQUEST: " + requestString);
            // (HTTP_METHOD, AUTH_HEADER aheader, String url, String token, String data, boolean foceDefault)

            // "application/json; charset=UTF-8"
            HttpResponse httpResponse = HTTPUtils.client.send(METHOD.POST, null, param.getValor(), requestString, ContentType.APPLICATION_JSON);
            if (httpResponse != null && httpResponse.getStatusLine() != null && httpResponse.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String response = HTTPUtils.client.readResponse(httpResponse);

                logger.info("CONFIRMAR_VENTA RESPONSE: " + response);

                // Es posible que no sea necesario el response si ya lo tratamos.
                if (!StringUtils.isBlank(response)) {
                    try {
                        Map<String, Object> map = new ObjectMapper().readValue(response, HashMap.class);
                        if (map != null) {
                            Integer code = (Integer) map.get("code");
                            if (code != null && code.intValue() == 200)
                                scss = true;
                            else
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "LLEIDANET ", (String) map.get("status")));
                        }
                    } catch (IOException e1) {
                        logger.error(e1.getMessage(), e1);
                    }
                }
            }

        } catch (Exception re) {
            logger.error(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
        }
        return scss;
    }

    public byte[] descargarFichero(String key) throws BusinessException, RuleException {
        String urlFile = key;
        byte[] data = null;

        clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(Long.parseLong(id)));

        urlFile += "&Cod=" + String.valueOf(clienteDTO.getId()) + "&Sec=" + String.valueOf(clienteDTO.getCodSec());

        GosUser user = JSFUtils.instance.getUser();
        if (!StringUtils.isBlank(user.getPersonalName())) {
            try {
                urlFile += "&user=" + URLEncoder.encode(user.getPersonalName(), "UTF-8");
            } catch (UnsupportedEncodingException e) {
                logger.error(e.getMessage(), e);
            }
        }

        BufferedInputStream input = null;

        if (!StringUtils.isBlank(urlFile)) {
            try {
                URL url = new URL(urlFile);
                data = IOUtils.toByteArray(url.openStream());

            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
            } finally {
                close(input);
            }
        }

        return data;
    }

    private void close(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public final ServiciosClienteSageBean getServiciosClienteSage() {
        return serviciosClienteSage;
    }

    public final void setServiciosClienteSage(ServiciosClienteSageBean serviciosClienteSage) {
        this.serviciosClienteSage = serviciosClienteSage;
    }

    public final Boolean getBotonSiVisible() {
        return botonSiVisible;
    }

    public final Boolean getBotonNoVisible() {
        return botonNoVisible;
    }

    public final void setBotonSiVisible(Boolean botonSiVisible) {
        this.botonSiVisible = botonSiVisible;
    }

    public final void setBotonNoVisible(Boolean botonNoVisible) {
        this.botonNoVisible = botonNoVisible;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

}
