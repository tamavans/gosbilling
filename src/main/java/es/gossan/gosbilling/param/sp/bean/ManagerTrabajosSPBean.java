package es.gossan.gosbilling.param.sp.bean;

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
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerTrabajosSPBean extends CRUDBean<TrabajosSPDTO, ITrabajosSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerTrabajosSPBean.class);

    private ITiposSPBusiness tiposSPBusiness;

    private List<TrabajosSPDTO> filterValue;

    private Long[] tipos = null;
    private List<TiposSPDTO> selectTipos = null;

    @Override
    public void init() {

        try {
            selectTipos = tiposSPBusiness.findAll(null);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        tipos = null;
        setDto(new TrabajosSPDTO());
        getDto().setOrder(null);
        setCriteria(new TrabajosSPDTO());
        setList(new ArrayList<TrabajosSPDTO>());
        super.find();
    }

    @Override
    public void prepareModify() {
        super.prepareModify();
        tipos = null;
        if (getDto().getTipos() != null) {
            tipos = new Long[getDto().getTipos().size()];
            for (int i = 0; i < tipos.length; i++) {
                tipos[i] = getDto().getTipos().get(i).getId();
            }
        }
    }

    public void saveOrUpdate() {
        if (getDto().getOrder() != null && getDto().getOrder().intValue() == 0) {
            getDto().setOrder(null);
        }

        if (getDto().getPresetTime() != null && getDto().getPresetTime().intValue() == 0) {
            getDto().setPresetTime(null);
        }

        if (tipos != null && tipos.length > 0) {
            getDto().setTipos(new ArrayList<TiposSPDTO>());
            for (Long id : tipos) {
                getDto().getTipos().add(new TiposSPDTO(id));
            }
        } else {
            getDto().setTipos(null);
        }

        super.saveOrUpdate();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new TrabajosSPDTO());
        getDto().setOrder(null);
        tipos = null;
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
                clean(null);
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
        return log;
    }

    /**
     * @return the filterValue
     */
    public List<TrabajosSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<TrabajosSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public Long[] getTipos() {
        return tipos;
    }

    public void setTipos(Long[] tipos) {
        this.tipos = tipos;
    }

    public List<TiposSPDTO> getSelectTipos() {
        return selectTipos;
    }

    public void setSelectTipos(List<TiposSPDTO> selectTipos) {
        this.selectTipos = selectTipos;
    }

}
