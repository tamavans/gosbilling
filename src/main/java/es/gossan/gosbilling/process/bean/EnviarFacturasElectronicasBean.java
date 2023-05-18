package es.gossan.gosbilling.process.bean;

import java.util.ArrayList;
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
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

public class EnviarFacturasElectronicasBean extends BasicBean {

    private static final long serialVersionUID = -2101678677254760561L;
    private static Logger logger = Logger.getLogger(EnviarFacturasElectronicasBean.class);

    // Business
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;

    // Pantalla
    private List<FormaPagoCODTO> listFormaPago;
    private List<CarteraCODTO> listCartera;
    private Long codFormaPago;
    private List<CarteraCODTO> listCarteraErr;
    private CarteraCODTO[] listCarteraSelected;
    private int percentageSent = 0;
    private boolean sending = false;
    private boolean stopShipping = false;
    private boolean activeShippingProcess = false;
    // Control

    @Override
    public void init() {
        try {
            cargarListFormaPago();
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
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void stopShipping() {
        stopShipping = true;
    }

    public void restoreShipping() {
        activeShippingProcess = false;
    }

    public void send() {
        activeShippingProcess = true;
        sending = true;
        stopShipping = false;

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    listCarteraErr = new ArrayList<>();
                    for (long i = 1; i < 11; i++) {
                        if (stopShipping)
                            break;
                        Thread.sleep(2500);
                        CarteraCODTO cartera = new CarteraCODTO();
                        cartera.setId(i);
                        cartera.setFactura(new FacturaBIDTO(i));
                        cartera.getFactura().setNumFactura("Factura" + i);
                        listCarteraErr.add(cartera);
                        percentageSent = (int) (i * 10);
                    }
                } catch (InterruptedException ex) {
                    logger.error(ex.getMessage(), ex);
                    Thread.currentThread().interrupt();
                } finally {
                    sending = false;
                    stopShipping = false;
                }
            }
        }).start();
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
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

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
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
        return sending;
    }

    public void setSending(boolean sending) {
        this.sending = sending;
    }

    public List<CarteraCODTO> getListCarteraErr() {
        return listCarteraErr;
    }

    public void setListCarteraErr(List<CarteraCODTO> listCarteraErr) {
        this.listCarteraErr = listCarteraErr;
    }

    public boolean isActiveShippingProcess() {
        return activeShippingProcess;
    }

    public void setActiveShippingProcess(boolean activeShippingProcess) {
        this.activeShippingProcess = activeShippingProcess;
    }

    public int getPercentageSent() {
        return percentageSent;
    }

    public void setPercentageSent(int percentageSent) {
        this.percentageSent = percentageSent;
    }

    public boolean isStopShipping() {
        return stopShipping;
    }

    public void setStopShipping(boolean stopShipping) {
        this.stopShipping = stopShipping;
    }

}
