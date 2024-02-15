package es.gossan.gosbilling.facturas.bi.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IEmpresaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;

public class EmpresaBean extends BasicBean {

    private static final long serialVersionUID = -1635002209254995528L;

    private static final Logger logger = Logger.getLogger(EmpresaBean.class);
    private static final String ISO_CODE_ESP = "ESP";

    private IEmpresaBIBusiness empresaBIBusiness;
    private EmpresaBIDTO empresa;
    private EmpresaBIDTO empresaSelected;
    private List<EmpresaBIDTO> listEmpresa;

    @Override
    public void init() {
        try {
            clean();
            cargarListEmpresa();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public void guardar() {
        try {
            if (empresa.getId() == null) {
                empresaBIBusiness.create(empresa);
            } else {
                empresaBIBusiness.modify(empresa);
            }

            clean();
            cargarListEmpresa();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar() {
        try {
            if (empresaSelected != null) {
                empresaBIBusiness.delete(empresaSelected);
                empresaSelected = null;

                clean();
                cargarListEmpresa();
            }
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void clean() {
        empresa = new EmpresaBIDTO();
        empresa.setPais(ISO_CODE_ESP);
    }

    private void cargarListEmpresa() throws BusinessException, RuleException {
        EmpresaBIDTO empresaFind = new EmpresaBIDTO();
        listEmpresa = empresaBIBusiness.findAll(empresaFind);
    }

    public void prepareModify() {
        if (empresaSelected != null) {
            empresa = UtilsEnum.instance.clone(empresaSelected);
            empresaSelected = null;
        }
    }

    public String redireccionSeriesFacturacion() {
        String view = null;
        if (empresaSelected != null && empresaSelected.getId() != null) {
            view = StaticRed.SERIES_FACTURACION + "?faces-redirect=true&amp;id=" + empresaSelected.getId();
        }
        return view;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }

    public List<EmpresaBIDTO> getListEmpresa() {
        return listEmpresa;
    }

    public void setListEmpresa(List<EmpresaBIDTO> listEmpresa) {
        this.listEmpresa = listEmpresa;
    }

    public EmpresaBIDTO getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaBIDTO empresa) {
        this.empresa = empresa;
    }

    public EmpresaBIDTO getEmpresaSelected() {
        return empresaSelected;
    }

    public void setEmpresaSelected(EmpresaBIDTO empresaSelected) {
        this.empresaSelected = empresaSelected;
    }

}
