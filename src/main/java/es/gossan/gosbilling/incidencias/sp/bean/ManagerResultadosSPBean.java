package es.gossan.gosbilling.incidencias.sp.bean;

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
import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerResultadosSPBean extends CRUDBean<ResultadoFinalSPDTO, IResultadoFinalSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger logger = Logger.getLogger(ManagerResultadosSPBean.class);

    private ITiposSPBusiness tiposSPBusiness;

    private List<ResultadoFinalSPDTO> filterValue;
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
        clean(null);
        setCriteria(new ResultadoFinalSPDTO());
        setList(new ArrayList<ResultadoFinalSPDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new ResultadoFinalSPDTO());
        tipos = null;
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

    @Override
    public void saveOrUpdate() {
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
        return logger;
    }

    /**
     * @return the filterValue
     */
    public List<ResultadoFinalSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<ResultadoFinalSPDTO> filterValue) {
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
