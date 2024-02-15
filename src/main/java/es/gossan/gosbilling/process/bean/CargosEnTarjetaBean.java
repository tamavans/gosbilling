package es.gossan.gosbilling.process.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.bean.FormaPagoEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.CobrosCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CobroCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;

public class CargosEnTarjetaBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -6148141713752904107L;

    private static final Logger logger = Logger.getLogger(CargosEnTarjetaBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private CobrosCOBusiness cobrosCOBusiness;

    private String emailNotificacion;
    private Long codFormaPago;
    private List<SelectItem> listSelectItemFormaPago;

    // flags
    private boolean enabledSubmit;// hablita/des el botón que lanza la recepción del fichero

    @Override
    public void init() {
        try {
            enabledSubmit = true;

            FormaPagoCODTO formaPago = new FormaPagoCODTO();
            formaPago.setIndTipo(FormaPagoEnum.TARJETA.getId());

            listSelectItemFormaPago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(formaPago));
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    public void lanzarAccion(ActionEvent evt) {

        if (StringUtils.isBlank(emailNotificacion)) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS)));
            return;
        }

        if (!EmailValidator.getInstance().isValid(StringUtils.trim(emailNotificacion))) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_MAIL, emailNotificacion)));
            return;
        }

        enabledSubmit = false;

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    CobroCODTO cobro;

                    cobro = new CobroCODTO();
                    cobro.setCodFormaPago(codFormaPago);
                    cobro.setEmailNotificacion(emailNotificacion);

                    cobrosCOBusiness.chargesCreditCard(cobro);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }).start();

        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGO_EN_TARJETA_SEGUNDO_PLANO)));
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isEnabledSubmit() {
        return enabledSubmit;
    }

    public void setEnabledSubmit(boolean enabledSubmit) {
        this.enabledSubmit = enabledSubmit;
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public List<SelectItem> getListSelectItemFormaPago() {
        return listSelectItemFormaPago;
    }

    public void setListSelectItemFormaPago(List<SelectItem> listSelectItemFormaPago) {
        this.listSelectItemFormaPago = listSelectItemFormaPago;
    }

    public Long getCodFormaPago() {
        return codFormaPago;
    }

    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    public CobrosCOBusiness getCobrosCOBusiness() {
        return cobrosCOBusiness;
    }

    public void setCobrosCOBusiness(CobrosCOBusiness cobrosCOBusiness) {
        this.cobrosCOBusiness = cobrosCOBusiness;
    }

    public final String getEmailNotificacion() {
        return emailNotificacion;
    }

    public final void setEmailNotificacion(String emailNotificacion) {
        this.emailNotificacion = emailNotificacion;
    }
}
