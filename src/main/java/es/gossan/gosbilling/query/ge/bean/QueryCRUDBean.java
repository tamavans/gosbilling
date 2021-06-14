package es.gossan.gosbilling.query.ge.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.query.ge.business.IQueryGEBusiness;
import es.gossan.gosbilling.query.ge.business.IQueryProcessGEBusiness;
import es.gossan.gosbilling.query.ge.business.ITipoQueryGEBusiness;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.TipoQueryGEDTO;

public class QueryCRUDBean extends CRUDBean<QueryGEDTO, IQueryGEBusiness> {

    private static final String SEPARADOR = ", ";
    /**
     * serila uid
     * 
     */
    private static final long serialVersionUID = -2991417343239108784L;
    private static final Logger logger = Logger.getLogger(QueryCRUDBean.class);

    private ITipoQueryGEBusiness tipoQueryGEBusiness;
    private IQueryProcessGEBusiness queryProcessGEBusiness;

    private List<SelectItem> procesos;
    private List<SelectItem> tipoQuery;
    private List<SelectItem> permisos;
    private boolean edicion = false;

    @Override
    public void init() {

        setDto(processRequest());

        if (getDto() != null) {
            try {
                getDto().setTipo(new TipoQueryGEDTO());
                setDto(getBusiness().findById(getDto()));
            } catch (BusinessException e) {
                // Error de sistema
                setDto(null);
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                // Error de sistema
                logger.debug(e.getMessage(), e);
                setDto(null);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
            edicion = true;
        } else {
            // Buscador y alta nueva
            setDto(new QueryGEDTO());
            getDto().setTipo(new TipoQueryGEDTO());
            getDto().getTipo().setId(TipoQueryEnum.INFORME_CONSULTA.getValor());
        }

        setCriteria(new QueryGEDTO());
        getCriteria().setTipo(new TipoQueryGEDTO());
        // tipoQuery = new ArrayList<SelectItem>();
        // for (TipoQueryEnum item : TipoQueryEnum.values()) {
        // tipoQuery.add(new SelectItem(item.getValor(), item.getEtiqueta()));
        // }
        try {
            tipoQuery = UtilsEnum.instance.parser2SelectItem(tipoQueryGEBusiness.findAll(null));
            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROCEDIMIENTO_VERIFICACION)) {
                tipoQuery.add(
                        new SelectItem(TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor(), TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getEtiqueta()));
                getCriteria().setMostrarPV(Boolean.TRUE);
            }
            procesos = UtilsEnum.instance.parser2SelectItem(queryProcessGEBusiness.findAll(null));

            permisos = new ArrayList<>();
            List<String> plist = getBusiness().permisosQuerys();
            if (plist != null && !plist.isEmpty()) {
                for (String p : plist) {
                    permisos.add(new SelectItem(p, p));
                }
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private QueryGEDTO processRequest() {
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        QueryGEDTO forma = null;
        try {
            forma = new QueryGEDTO();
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
                setOutcome(StaticRed.BUSCAR_QUERY + StaticRed.JSF_STATIC_REDIRECT);
                break;
            case DELETE:
                setSelected(null);
                find();
                break;
            default:
                break;
        }
    }

    public String redireccionaUpdate() {
        if (getSelected() != null) {
            return StaticRed.EDICION_QUERY + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId());
        }
        return null;
    }

    public void informaCampos(ActionEvent event) {
        getDto().setTxtField(null);
        if (!StringUtils.isBlank(getDto().getTxtQuery())) {
            List<String> list = ParserQueryEnum.instance.getSelectFields(getDto().getTxtQuery());
            if (list != null && !list.isEmpty()) {
                StringBuilder sbuild = new StringBuilder();
                for (String item : list) {
                    sbuild.append(item).append(SEPARADOR);
                }
                getDto().setTxtField(sbuild.toString());
                getDto().setTxtField(getDto().getTxtField().substring(0, getDto().getTxtField().length() - SEPARADOR.length()));
            }
        }
    }

    public String volver() {
        return StaticRed.BUSCAR_QUERY + StaticRed.JSF_STATIC_REDIRECT;
    }

    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the tipoQuery
     */
    public List<SelectItem> getTipoQuery() {
        return tipoQuery;
    }

    /**
     * @param tipoQuery
     *            the tipoQuery to set
     */
    public void setTipoQuery(List<SelectItem> tipoQuery) {
        this.tipoQuery = tipoQuery;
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

    /**
     * @return the tipoQueryGEBusiness
     */
    public ITipoQueryGEBusiness getTipoQueryGEBusiness() {
        return tipoQueryGEBusiness;
    }

    /**
     * @param tipoQueryGEBusiness
     *            the tipoQueryGEBusiness to set
     */
    public void setTipoQueryGEBusiness(ITipoQueryGEBusiness tipoQueryGEBusiness) {
        this.tipoQueryGEBusiness = tipoQueryGEBusiness;
    }

    public IQueryProcessGEBusiness getQueryProcessGEBusiness() {
        return queryProcessGEBusiness;
    }

    public void setQueryProcessGEBusiness(IQueryProcessGEBusiness queryProcessGEBusiness) {
        this.queryProcessGEBusiness = queryProcessGEBusiness;
    }

    public List<SelectItem> getProcesos() {
        return procesos;
    }

    public void setProcesos(List<SelectItem> procesos) {
        this.procesos = procesos;
    }

    public List<SelectItem> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<SelectItem> permisos) {
        this.permisos = permisos;
    }

}
