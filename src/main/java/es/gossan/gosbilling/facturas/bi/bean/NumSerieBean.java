package es.gossan.gosbilling.facturas.bi.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IEmpresaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;

public class NumSerieBean extends BasicBean {

    private static final long serialVersionUID = -395448135151014792L;

    private static final Logger logger = Logger.getLogger(NumSerieBean.class);

    private IEmpresaBIBusiness empresaBIBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;
    private NumSerieBIDTO numSerie;
    private NumSerieBIDTO numSerieSelected;
    private List<NumSerieBIDTO> listNumSerie;

    // param
    private Long codEmpresa;
    private EmpresaBIDTO empresa = null;

    @Override
    public void init() {
        try {
            codEmpresa = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()));
            clean();
            cargarListNumSerie();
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
            if (numSerie.getId() == null) {
                numSerie.setEmpresa(empresa);
                numSerieBIBusiness.create(numSerie);
            } else {
                numSerieBIBusiness.modify(numSerie);
            }

            clean();
            cargarListNumSerie();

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
            if (numSerieSelected != null) {
                numSerieBIBusiness.delete(numSerieSelected);
                numSerieSelected = null;

                clean();
                cargarListNumSerie();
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
        numSerie = new NumSerieBIDTO();

    }

    private void cargarListNumSerie() throws BusinessException, RuleException {
        empresa = empresaBIBusiness.findById(new EmpresaBIDTO(codEmpresa));
        NumSerieBIDTO filtroNumSerie = new NumSerieBIDTO();
        filtroNumSerie.setEmpresa(empresa);
        listNumSerie = numSerieBIBusiness.find(filtroNumSerie);
    }

    public void prepareModify() {
        if (numSerieSelected != null) {
            numSerie = UtilsEnum.instance.clone(numSerieSelected);
            numSerieSelected = null;
        }
    }

    public String redireccionFormatoSeriesFacturacion() {
        String view = null;
        if (numSerieSelected != null && numSerieSelected.getId() != null) {
            view = StaticRed.FORMATO_SERIES_FACTURACION + "?faces-redirect=true&amp;id=" + numSerieSelected.getId();
        }
        return view;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public List<NumSerieBIDTO> getListNumSerie() {
        return listNumSerie;
    }

    public void setListNumSerie(List<NumSerieBIDTO> listNumSerie) {
        this.listNumSerie = listNumSerie;
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

    public NumSerieBIDTO getNumSerieSelected() {
        return numSerieSelected;
    }

    public void setNumSerieSelected(NumSerieBIDTO numSerieSelected) {
        this.numSerieSelected = numSerieSelected;
    }

    public Long getCodEmpresa() {
        return codEmpresa;
    }

    public void setCodEmpresa(Long codEmpresa) {
        this.codEmpresa = codEmpresa;
    }

    public EmpresaBIDTO getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaBIDTO empresa) {
        this.empresa = empresa;
    }

}
