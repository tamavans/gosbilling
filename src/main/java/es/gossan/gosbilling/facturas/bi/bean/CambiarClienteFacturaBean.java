package es.gossan.gosbilling.facturas.bi.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.lucene.bean.GosLuCliente;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;

public class CambiarClienteFacturaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2899391332719208517L;

    private static Logger logger = Logger.getLogger(CambiarClienteFacturaBean.class);

    private IGosLuceneBusiness gosLuceneBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private GosLuceneDataDTO selected;
    private FacturaBIDTO factura;
    private boolean mostrar;
    private CallBackAction cba;

    @Override
    public void init() {
    }

    public List<GosLuceneDataDTO> complete(String query) {
        List<GosLuceneDataDTO> list = null;
        GosLuceneQueryDTO queryDto = new GosLuceneQueryDTO();

        if (!StringUtils.isEmpty(query)) {
            queryDto.setQueryString(query.trim());
            try {
                list = gosLuceneBusiness.search(queryDto, new String[] { GosLuCliente.COD_CLIENTE.getValue(), GosLuCliente.NOMBRE.getValue(),
                        GosLuCliente.PRIMER_APELLIDO.getValue(), GosLuCliente.SEGUNDO_APELLIDO.getValue() });
            } catch (RuleException e) {
                list = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return list;
    }

    /**
     * 
     * @param codAbonado
     * @param cba
     *            lo llama si el codigo de abonado es traspasado.
     */
    public void abrir(CallBackAction cba, FacturaBIDTO origen) {
        mostrar = true;
        this.cba = cba;
        this.factura = origen;
    }

    public void cerrar() {
        mostrar = false;
    }

    public void realizarAccionGenerica(ActionEvent evt) {
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
        if (selected != null) {
            try {
                ClienteCCDTO cliente = clienteCCBusiness.findById(selected.getCliente());
                facturaBIBusiness.cambioCliente(factura, cliente);
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                if (cba != null) {
                    cba.action();
                }
                mostrar = false;
            } catch (RuleException e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        } else {
            // Es obligatorio seleccionar el cliente
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAMBIAR_ABONADO_CLIENTE_OBL)));
        }
    }

    /**
     * @return the gosLuceneBusiness
     */
    public IGosLuceneBusiness getGosLuceneBusiness() {
        return gosLuceneBusiness;
    }

    /**
     * @param gosLuceneBusiness
     *            the gosLuceneBusiness to set
     */
    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    /**
     * @return the selected
     */
    public GosLuceneDataDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(GosLuceneDataDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the mostrar
     */
    public boolean isMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
    }

    public FacturaBIDTO getFactura() {
        return factura;
    }

    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}
