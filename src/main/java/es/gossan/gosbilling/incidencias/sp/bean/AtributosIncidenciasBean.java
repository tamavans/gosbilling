package es.gossan.gosbilling.incidencias.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasAtributosMastSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosMastSPDTO;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;

public class AtributosIncidenciasBean extends CRUDBean<IncidenciasAtributosMastSPDTO, IIncidenciasAtributosMastSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4966561973925071241L;
    private static final Logger logger = Logger.getLogger(AtributosIncidenciasBean.class);

    private ITiposSPBusiness tiposSPBusiness;

    private List<SelectItem> tipos = null;
    private List<SelectItem> tipoCampo = null;

    public AtributosIncidenciasBean() {
    }

    @Override
    public void init() {
        try {
            tipos = UtilsEnum.instance.parser2SelectItem(tiposSPBusiness.findAll(null));

            tipoCampo = new ArrayList<SelectItem>();
            for (TipoAtributosIncidencias item : TipoAtributosIncidencias.values()) {
                tipoCampo.add(new SelectItem(item.getValor(), UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.INCIDENCIAS_ATRIBUTOS_IND_TIPO + String.valueOf(item.getValor()))));
            }

            setDto(new IncidenciasAtributosMastSPDTO());
            setCriteria(new IncidenciasAtributosMastSPDTO());
            setList(new ArrayList<IncidenciasAtributosMastSPDTO>());
            super.typeSearch = MODE_FIND.ALL;
            super.find();
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            setDto(null);
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            setDto(null);
        }
    }

    public void checkIndObligatorio() {
        if (!getDto().isBindVisible())
            getDto().setBindObligatorio(false);
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new IncidenciasAtributosMastSPDTO());
    }

    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new IncidenciasAtributosMastSPDTO());
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the tiposSPBusiness
     */
    public final ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    /**
     * @param tiposSPBusiness
     *            the tiposSPBusiness to set
     */
    public final void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    /**
     * @return the tipos
     */
    public final List<SelectItem> getTipos() {
        return tipos;
    }

    /**
     * @param tipos
     *            the tipos to set
     */
    public final void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

    /**
     * @return the tipoCampo
     */
    public final List<SelectItem> getTipoCampo() {
        return tipoCampo;
    }

    /**
     * @param tipoCampo
     *            the tipoCampo to set
     */
    public final void setTipoCampo(List<SelectItem> tipoCampo) {
        this.tipoCampo = tipoCampo;
    }

}
