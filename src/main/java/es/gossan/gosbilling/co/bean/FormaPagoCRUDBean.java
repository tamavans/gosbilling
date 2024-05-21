package es.gossan.gosbilling.co.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.facturas.bi.business.IEmpresaBIBusiness;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class FormaPagoCRUDBean extends CRUDBean<FormaPagoCODTO, IFormaPagoCOBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -625025876654672458L;
    private static Logger logger = Logger.getLogger(FormaPagoCRUDBean.class);

    private IEmpresaBIBusiness empresaBIBusiness;

    private List<SelectItem> comboN19;
    private boolean edicion = false;
    private List<SelectItem> comboIndTipo;
    private List<SelectItem> comboEmpresas;

    @Override
    public void init() {
        try {
            setDto(processRequest());

            if (getDto() != null) {
                setDto(getBusiness().findById(getDto()));

                edicion = true;
            } else {
                setDto(new FormaPagoCODTO());
                getDto().setIndTipo(FormaPagoEnum.DEFECTO.getId());
            }

            cargarComboN19();

            cargarComboIndTipo();

            comboEmpresas = UtilsEnum.instance.parser2SelectItem(empresaBIBusiness.findAll(null));
            
            if (getDto().getIndTipo() == FormaPagoEnum.DOMICILIACION.getId()) {
            	getDto().setBindPagoCobrado(false);
            }

            setCriteria(new FormaPagoCODTO());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void cargarComboN19() {
        comboN19 = new ArrayList<>();
        comboN19.add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_COMBO_N19 + "0")));
        comboN19.add(new SelectItem(1, "COR1 -NO USAR-"));
        comboN19.add(new SelectItem(4, "CORE"));
        comboN19.add(new SelectItem(5, "B2B"));
    }

    private void cargarComboIndTipo() {
        comboIndTipo = new ArrayList<>();
        for (FormaPagoEnum formaPagoEnum : FormaPagoEnum.values()) {
            comboIndTipo.add(new SelectItem(formaPagoEnum.getId(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_COMBO_IND_TIPO + formaPagoEnum.getId())));
        }
    }

    private FormaPagoCODTO processRequest() {
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        FormaPagoCODTO forma = null;
        try {
            forma = new FormaPagoCODTO();
            forma.setId(Long.parseLong(sid));
        } catch (Exception ex) {
            forma = null;
        }
        return forma;
    }

    @Override
    public void find() {
        if (!StringUtils.isBlank(getCriteria().getName())) {
            getCriteria().setName("%" + getCriteria().getName() + "%");
        } else {
            getCriteria().setName(null);
        }

        super.find();
    }

    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
                setOutcome(StaticRed.BUSCAR_FORMA_PAGO + StaticRed.JSF_STATIC_REDIRECT);
                break;
            case DELETE:
                setDto(new FormaPagoCODTO());
                find();
                break;
            default:
                break;
        }
    }

    public String redireccionaUpdate() {
        if (getSelected() != null) {
            return StaticRed.EDICION_FORMA_PAGO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + getSelected().getId();
        }
        return null;
    }

    public String volver() {
        return StaticRed.BUSCAR_FORMA_PAGO + StaticRed.JSF_STATIC_REDIRECT;
    }

    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos nada
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the comboN19
     */
    public List<SelectItem> getComboN19() {
        return comboN19;
    }

    /**
     * @param comboN19
     *            the comboN19 to set
     */
    public void setComboN19(List<SelectItem> comboN19) {
        this.comboN19 = comboN19;
    }

    /**
     * @return the edicion
     */
    public boolean isEdicion() {
        return edicion;
    }

    /**
     * @param edicion
     *            the edicion to set
     */
    public void setEdicion(boolean edicion) {
        this.edicion = edicion;
    }

    public List<SelectItem> getComboIndTipo() {
        return comboIndTipo;
    }

    public void setComboIndTipo(List<SelectItem> comboIndTipo) {
        this.comboIndTipo = comboIndTipo;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }

    public List<SelectItem> getComboEmpresas() {
        return comboEmpresas;
    }

    public void setComboEmpresas(List<SelectItem> comboEmpresas) {
        this.comboEmpresas = comboEmpresas;
    }
}
