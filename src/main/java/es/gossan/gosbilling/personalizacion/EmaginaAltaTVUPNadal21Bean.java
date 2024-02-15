package es.gossan.gosbilling.personalizacion;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class EmaginaAltaTVUPNadal21Bean extends BasicBean {

    private static final long serialVersionUID = 2848485864886709801L;

    private static final Logger logger = Logger.getLogger(EmaginaAltaTVUPNadal21Bean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private transient GossanBEConnector gossanBEConnector;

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
    }

    public String aceptarContratar() {
        String outcome = null;
        try {
            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(),
                    gossanBEConnector.urlService() + "/app/clients/emagina/tv-up/contratar-emagina-tv-nadal-21/" + cliente.getId(), null, null);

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

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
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

    public GossanBEConnector getGossanBEConnector() {
        return gossanBEConnector;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }

}
