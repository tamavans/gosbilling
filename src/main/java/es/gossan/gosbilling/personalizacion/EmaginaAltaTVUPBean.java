package es.gossan.gosbilling.personalizacion;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.ManageToken;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class EmaginaAltaTVUPBean extends BasicBean {

    private static final long serialVersionUID = -4546852700195319449L;

    private static final Logger logger = Logger.getLogger(EmaginaAltaTVUPBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private String urlBE;
    private String usrBE;
    private String pwdBE;

    private ClienteCCDTO cliente;

    @Override
    public void init() {
        String scodcliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        if (!StringUtils.isBlank(scodcliente)) {
            try {
                cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(Long.parseLong(scodcliente)));
            } catch (Exception ex) {
                cliente = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        if (cliente != null) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlBE = param.getValor();
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_USR);
                    if (param != null)
                        usrBE = param.getValor();
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_PWD);
                    if (param != null)
                        pwdBE = param.getValor();
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    public String aceptarContratar() {
        String outcome = null;
        try {
            Map<String, String> header = new HashMap<>();
            header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
            header.put(HttpHeaders.AUTHORIZATION, ManageToken.instance.getToken(urlBE, usrBE, pwdBE));

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, header,
                    urlBE + "app/clients/emagina/tv-up/instalacion/" + cliente.getId(), null, null);

            if (response == null) {
                throw new GosConnectionException("Response null");
            }

            if (response.getCode() != HttpStatus.SC_OK) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, HTTPUtils.client.readResponse(response)));
            } else {
                outcome = new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(cliente.getId()).toString();
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }

        return outcome;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

}
