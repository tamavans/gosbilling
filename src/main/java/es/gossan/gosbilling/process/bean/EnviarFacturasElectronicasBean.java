package es.gossan.gosbilling.process.bean;

import java.util.Arrays;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.facturae.business.GenDebitoB2BrouterBusiness;
import es.gossan.gosbilling.facturae.business.GetDebitoLogDTO;

public class EnviarFacturasElectronicasBean extends BasicBean {

    private static final long serialVersionUID = -2101678677254760561L;
    private static Logger logger = Logger.getLogger(EnviarFacturasElectronicasBean.class);

    // Business
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private GenDebitoB2BrouterBusiness genDebitoB2BrouterBusiness;

    // Pantalla
    private List<FormaPagoCODTO> listFormaPago;
    private List<CarteraCODTO> listCartera;
    private Long codFormaPago;
    private CarteraCODTO[] listCarteraSelected;
    private boolean activeShippingProcess = false;
    // Control

    @Override
    public void init() {
        try {
            cargarListFormaPago();

            activeShippingProcess = genDebitoB2BrouterBusiness.isSending();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void cargarListFormaPago() throws BusinessException, RuleException {
        listFormaPago = formaPagoCOBusiness.findAll(null);
    }

    public void find() {
        try {
            if (codFormaPago == null) {
                listCartera = null;
            } else {
                CarteraCODTO cartera = new CarteraCODTO();
                cartera.setIndFormapago(codFormaPago);
                listCartera = carteraCOBusiness.find(cartera);
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void stopShipping() {
        genDebitoB2BrouterBusiness.stopShipping();
    }

    public void restoreShipping() {
        activeShippingProcess = false;
    }

    public void send() {
        try {
            if (listCarteraSelected == null || listCarteraSelected.length <= 0) {
                throw new RuleException("Seleccione al menos una factura antes de solicitar el envío.");
            }

            activeShippingProcess = true;
            genDebitoB2BrouterBusiness.send(Arrays.asList(listCarteraSelected));
            listCartera = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public List<FormaPagoCODTO> getListFormaPago() {
        return listFormaPago;
    }

    public void setListFormaPago(List<FormaPagoCODTO> listFormaPago) {
        this.listFormaPago = listFormaPago;
    }

    public List<CarteraCODTO> getListCartera() {
        return listCartera;
    }

    public void setListCartera(List<CarteraCODTO> listCartera) {
        this.listCartera = listCartera;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public Long getCodFormaPago() {
        return codFormaPago;
    }

    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    public CarteraCODTO[] getListCarteraSelected() {
        return listCarteraSelected;
    }

    public void setListCarteraSelected(CarteraCODTO[] listCarteraSelected) {
        this.listCarteraSelected = listCarteraSelected;
    }

    public boolean isSending() {
        return genDebitoB2BrouterBusiness.isSending();
    }

    public List<GetDebitoLogDTO> getListGetDebitoLog() {
        return genDebitoB2BrouterBusiness.getListGetDebitoLog();
    }

    public boolean isActiveShippingProcess() {
        return activeShippingProcess;
    }

    public void setActiveShippingProcess(boolean activeShippingProcess) {
        this.activeShippingProcess = activeShippingProcess;
    }

    public float getPercentageSent() {
        return genDebitoB2BrouterBusiness.getPercentageSent();
    }

    public boolean isStopShipping() {
        return genDebitoB2BrouterBusiness.isStopShipping();
    }

    public void setGenDebitoB2BrouterBusiness(GenDebitoB2BrouterBusiness genDebitoB2BrouterBusiness) {
        this.genDebitoB2BrouterBusiness = genDebitoB2BrouterBusiness;
    }
}
