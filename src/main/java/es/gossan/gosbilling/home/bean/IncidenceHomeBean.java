package es.gossan.gosbilling.home.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.lucene.business.SearchLuceneIncidence;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesUsuariosSPDTO;

public class IncidenceHomeBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -7223159521134382656L;

    private static Logger logger = Logger.getLogger(IncidenceHomeBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;
    private SearchLuceneIncidence luceneIncidenceBusiness;

    private List<IncidenciasPasosSPDTO> incidenciasPendientes;
    private String outcome = null;

    private boolean loaded = false;
    private boolean activeLuceneIndex = false;

    @Override
    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVE_LUCENE_SEARCH_INCIDENCE);
            activeLuceneIndex = param != null && !StringUtils.isBlank(param.getValor());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void lazyLoader() {
        try {

            List<AsignacionesSPDTO> asignaciones = null;
            List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness
                    .find(new AsignacionesUsuariosSPDTO(null, JSFUtils.instance.getUser().getUsername()));
            if (asigusu != null && !asigusu.isEmpty()) {
                asignaciones = new ArrayList<>();
                for (AsignacionesUsuariosSPDTO item : asigusu) {
                    asignaciones.add(item.getAsignacion());
                }
            }
            asigusu = null;

            IncidenciasPasosSPDTO filtroIPasos = new IncidenciasPasosSPDTO();
            filtroIPasos.setAsignaciones(asignaciones);

            if (activeLuceneIndex) {
                filtroIPasos.setFilterNotStatus(EstadosSPEnum.FINAL.getValue());
                incidenciasPendientes = luceneIncidenceBusiness.search(filtroIPasos);
            } else {
                incidenciasPendientes = incidenciasPasosSPBusiness.find4Home(filtroIPasos);
            }

            loaded = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void irAIncidencia(ActionEvent evt) {
        outcome = null;
        IncidenciasPasosSPDTO ele = (IncidenciasPasosSPDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null) {
            outcome = StaticRed.ALTA_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + ele.getIncidencia().getId() + StaticRed.AND + AttributeEnum.BACK_HOME.name().toLowerCase() + "=1";
        }
    }

    public void irACliente(ActionEvent evt) {
        outcome = null;
        IncidenciasPasosSPDTO ele = (IncidenciasPasosSPDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null && ele.getIncidencia() != null && ele.getIncidencia().getCliente() != null
                && ele.getIncidencia().getCliente().getId() != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + ele.getIncidencia().getCliente().getId();
        }
    }

    public void irAAbonado(ActionEvent evt) {
        outcome = null;
        IncidenciasPasosSPDTO ele = (IncidenciasPasosSPDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null && ele.getIncidencia() != null && ele.getIncidencia().getAbonado() != null
                && ele.getIncidencia().getAbonado().getId() != null) {
            outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + ele.getIncidencia().getAbonado().getId();
        }
    }

    public String redireccionar() {
        return outcome;
    }

    public List<IncidenciasPasosSPDTO> getIncidenciasPendientes() {
        return incidenciasPendientes;
    }

    public void setIncidenciasPendientes(List<IncidenciasPasosSPDTO> incidenciasPendientes) {
        this.incidenciasPendientes = incidenciasPendientes;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setAsignacionesUsuariosSPBusiness(IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness) {
        this.asignacionesUsuariosSPBusiness = asignacionesUsuariosSPBusiness;
    }

    public void setLuceneIncidenceBusiness(SearchLuceneIncidence luceneIncidenceBusiness) {
        this.luceneIncidenceBusiness = luceneIncidenceBusiness;
    }

    public boolean isLoaded() {
        return loaded;
    }

    public void setLoaded(boolean loaded) {
        this.loaded = loaded;
    }

}
