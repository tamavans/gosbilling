package es.gossan.gosbilling.ge.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.business.ITecnologiaAtributoGEBusiness;
import es.gossan.gosbilling.ge.business.ITecnologiaGEBusiness;
import es.gossan.gosbilling.ge.dto.TecnologiaAtributoGEDTO;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.TipoCampoAtributoEnum;
import es.gossan.gosbilling.param.cc.dto.TiposAtributoCCEnum;

public class ManagerTechnoBean extends CRUDBean<TecnologiaGEDTO, ITecnologiaGEBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7485296254442321601L;

    private static Logger logger = Logger.getLogger(ManagerTechnoBean.class);

    private ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness;
    private IAtributosBusiness atributosBusiness;

    private List<TecnologiaGEDTO> filteredValue;
    private Long[] atributosAsignados = null;
    private List<AtributosDTO> atributos = null;

    @Override
    public void init() {
        atributosAsignados = null;
        setDto(new TecnologiaGEDTO());
        setCriteria(new TecnologiaGEDTO());
        setList(new ArrayList<TecnologiaGEDTO>());
        try {
            atributos = atributosBusiness.find(new AtributosDTO().setTipoObject(TiposAtributoCCEnum.ABONADOS.getValue()));
            if (atributos != null && !atributos.isEmpty()) {
                for (AtributosDTO a : atributos) {
                    if (a.getIndTipoCampo() != null && a.getIndTipoCampo().intValue() == TipoCampoAtributoEnum.COMBO.getValor())
                        a.setName(StringUtils.substringBefore(a.getName(), ";"));
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            atributos = null;
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            atributos = null;
        }
        super.find();
    }

    public void saveOrUpdate() {
        if (!StringUtils.isBlank(getDto().getName())) {
            if (atributosAsignados != null) {
                getDto().setAtributos(new ArrayList<>());
                for (Long val : atributosAsignados)
                    getDto().getAtributos().add(new AtributosDTO(val));
            }
            super.saveOrUpdate();
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_EMPTY_NAME)));
        }
        // liberamos referencias que no se van a usar
        getDto().setAtributos(null);
    }

    @Override
    public void prepareModify() {
        super.prepareModify();
        try {
            List<TecnologiaAtributoGEDTO> elist = tecnologiaAtributoGEBusiness
                    .find(new TecnologiaAtributoGEDTO().setCodTecnologiaObject(getDto().getId()));
            if (elist != null && !elist.isEmpty()) {
                atributosAsignados = new Long[elist.size()];
                for (int i = 0, max = elist.size(); i < max; i++)
                    atributosAsignados[i] = elist.get(i).getCodAtributo();
            } else {
                atributosAsignados = null;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            atributosAsignados = null;
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            atributosAsignados = null;
        }
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new TecnologiaGEDTO());
        atributosAsignados = null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new TecnologiaGEDTO());
                atributosAsignados = null;
                find();
                break;

            default:
                break;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return logger;
    }

    public List<TecnologiaGEDTO> getFilteredValue() {
        return filteredValue;
    }

    public void setFilteredValue(List<TecnologiaGEDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

    public ITecnologiaAtributoGEBusiness getTecnologiaAtributoGEBusiness() {
        return tecnologiaAtributoGEBusiness;
    }

    public void setTecnologiaAtributoGEBusiness(ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness) {
        this.tecnologiaAtributoGEBusiness = tecnologiaAtributoGEBusiness;
    }

    public IAtributosBusiness getAtributosBusiness() {
        return atributosBusiness;
    }

    public void setAtributosBusiness(IAtributosBusiness atributosBusiness) {
        this.atributosBusiness = atributosBusiness;
    }

    public Long[] getAtributosAsignados() {
        return atributosAsignados;
    }

    public void setAtributosAsignados(Long[] atributosAsignados) {
        this.atributosAsignados = atributosAsignados;
    }

    public List<AtributosDTO> getAtributos() {
        return atributos;
    }

    public void setAtributos(List<AtributosDTO> atributos) {
        this.atributos = atributos;
    }

}
