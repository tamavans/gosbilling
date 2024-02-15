package es.gossan.gosbilling.facturas.bi.bean;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionConceptoBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionConceptoBIDTO;

public class VerFacturaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2476998383867653389L;

    private static final Logger logger = Logger.getLogger(VerFacturaBean.class);

    private IFacturaBIBusiness facturaBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;

    private FacturaBIDTO factura;
    private List<FacturaConceptoBIDTO> conceptos;

    @Override
    public void init() {
        Long id = null;
        factura = null;
        try {
            try {
                id = Long.parseLong(StringUtils.trim(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase())));
            } catch (Exception ex) {
                id = null;
            }
            if (id != null) {
                try {
                    factura = facturaBIBusiness.findById(new FacturaBIDTO(id));
                } catch (RuleException e) {
                    factura = null;
                }
                if (factura != null) {
                    clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(factura.getCodCliente()));
                    conceptos = factura.getConceptos();
                    // conceptos = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(id));
                } else {
                    FacturaSimulacionBIDTO fs = facturaSimulacionBIBusiness.findById(new FacturaSimulacionBIDTO(id));
                    clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(fs.getCodCliente()));
                    factura = new FacturaBIDTO();
                    BeanUtils.copyProperties(factura, fs);
                    fs = null;
                    List<FacturaSimulacionConceptoBIDTO> fslist = facturaSimulacionConceptoBIBusiness.find(new FacturaSimulacionConceptoBIDTO(id));
                    if (fslist != null && !fslist.isEmpty()) {
                        conceptos = new ArrayList<>();
                        FacturaConceptoBIDTO c = null;
                        for (FacturaSimulacionConceptoBIDTO sc : fslist) {
                            c = new FacturaConceptoBIDTO();
                            c.setDesConcepto(sc.getDesConcepto());
                            c.setImpConcepto(sc.getImpConcepto());
                            c.setNumUnidades(sc.getNumUnidades());
                            c.setTipConcepto(sc.getTipConcepto());
                            c.setIndDebe(sc.getIndDebe());
                            conceptos.add(c);
                        }
                    }
                }

                factura.setName(TipoDocumentoEnum.inverse(factura.getTipDocum()).getName());
                if (factura.getIndFormapago() != null) {
                    FormaPagoCODTO f = formaPagoCOBusiness.findById(new FormaPagoCODTO(factura.getIndFormapago()));
                    factura.setTxtFormapago(f.getName());
                }
            }
        } catch (BusinessException e) {
            factura = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            factura = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (IllegalAccessException | InvocationTargetException e) {
            factura = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public String volver(ActionEvent e) {
        return StaticRed.FACTURAS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + factura.getCodCliente();
    }

    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public IFacturaSimulacionBIBusiness getFacturaSimulacionBIBusiness() {
        return facturaSimulacionBIBusiness;
    }

    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
    }

    public IFacturaSimulacionConceptoBIBusiness getFacturaSimulacionConceptoBIBusiness() {
        return facturaSimulacionConceptoBIBusiness;
    }

    public void setFacturaSimulacionConceptoBIBusiness(IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness) {
        this.facturaSimulacionConceptoBIBusiness = facturaSimulacionConceptoBIBusiness;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    public List<FacturaConceptoBIDTO> getConceptos() {
        return conceptos;
    }

    public void setConceptos(List<FacturaConceptoBIDTO> conceptos) {
        this.conceptos = conceptos;
    }

    public FacturaBIDTO getFactura() {
        return factura;
    }

    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

}
