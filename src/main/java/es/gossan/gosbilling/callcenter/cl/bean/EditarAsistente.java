package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IAsistenteCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class EditarAsistente extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2678830191127353426L;
    private static final Logger logger = Logger.getLogger(EditarAsistente.class);

    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private IResultadoFinalSPBusiness resultadoFinalSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IAsistenteCLBusiness asistenteCLBusiness;
    private ITiposSPBusiness tiposSPBusiness;

    private List<SelectItem> resultados;
    private List<SelectItem> trabajos;
    private List<SelectItem> prioridades;
    private List<AsignacionesSPDTO> asignaciones;
    private AsignacionesSPDTO[] asigSelected;
    private List<SelectItem> tipos;

    private AsistenteCLDTO dto = null;

    private boolean alta = false;

    @Override
    public void init() {
        try {
            trabajos = UtilsEnum.instance.parser2SelectItem(trabajosSPBusiness.findAll(null));
            prioridades = UtilsEnum.instance.parser2SelectItem(prioridadesSPBusiness.findAll(null));
            resultados = UtilsEnum.instance.parser2SelectItem(resultadoFinalSPBusiness.findAll(null));
            tipos = UtilsEnum.instance.parser2SelectItem(tiposSPBusiness.findAll(null));

            asignaciones = asignacionesSPBusiness.findAll(null);

            alta = false;
            try {
                dto = asistenteCLBusiness.findById(new AsistenteCLDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name()
                        .toLowerCase()))));
            } catch (Exception ex) {
                logger.error(ex.getMessage());
                dto = null;
            }
            if (dto == null) {
                dto = new AsistenteCLDTO();
                alta = true;
            } else {
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    List<AsignacionesSPDTO> elist = new ArrayList<AsignacionesSPDTO>();
                    for (AsistenteAsignacionesCLDTO item : dto.getAsignaciones()) {
                        elist.add(new AsignacionesSPDTO(item.getCodAsignacion()));
                    }
                    asigSelected = elist.toArray(new AsignacionesSPDTO[] {});
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /*
     * TODO Crea/Edita el asistente.
     * 
     * @return
     */
    public String guardar() {
        List<AsistenteAsignacionesCLDTO> asistenteAsignaciones = new ArrayList<AsistenteAsignacionesCLDTO>();
        String retorno = "";

        try {

            if (this.asigSelected != null && this.asigSelected.length > 0) {
                for (AsignacionesSPDTO item : asigSelected) {
                    asistenteAsignaciones.add(new AsistenteAsignacionesCLDTO(null, item.getId()));
                }

                dto.setAsignaciones(asistenteAsignaciones);
            } else {
                dto.setAsignaciones(null);
            }

            if (alta) {
                asistenteCLBusiness.create(dto);
            } else {
                asistenteCLBusiness.modify(dto);
            }

            retorno = StaticRed.CALL_CENTER_MANAGER_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT;

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return retorno;
    }

    public String cancelar() {
        return StaticRed.CALL_CENTER_MANAGER_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the trabajosSPBusiness
     */
    public final ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public final void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    /**
     * @return the prioridadesSPBusiness
     */
    public final IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    /**
     * @param prioridadesSPBusiness
     *            the prioridadesSPBusiness to set
     */
    public final void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    /**
     * @return the resultadoFinalSPBusiness
     */
    public final IResultadoFinalSPBusiness getResultadoFinalSPBusiness() {
        return resultadoFinalSPBusiness;
    }

    /**
     * @param resultadoFinalSPBusiness
     *            the resultadoFinalSPBusiness to set
     */
    public final void setResultadoFinalSPBusiness(IResultadoFinalSPBusiness resultadoFinalSPBusiness) {
        this.resultadoFinalSPBusiness = resultadoFinalSPBusiness;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public final IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the asistenteCLBusiness
     */
    public final IAsistenteCLBusiness getAsistenteCLBusiness() {
        return asistenteCLBusiness;
    }

    /**
     * @param asistenteCLBusiness
     *            the asistenteCLBusiness to set
     */
    public final void setAsistenteCLBusiness(IAsistenteCLBusiness asistenteCLBusiness) {
        this.asistenteCLBusiness = asistenteCLBusiness;
    }

    /**
     * @return the resultados
     */
    public final List<SelectItem> getResultados() {
        return resultados;
    }

    /**
     * @param resultados
     *            the resultados to set
     */
    public final void setResultados(List<SelectItem> resultados) {
        this.resultados = resultados;
    }

    /**
     * @return the trabajos
     */
    public final List<SelectItem> getTrabajos() {
        return trabajos;
    }

    /**
     * @param trabajos
     *            the trabajos to set
     */
    public final void setTrabajos(List<SelectItem> trabajos) {
        this.trabajos = trabajos;
    }

    /**
     * @return the prioridades
     */
    public final List<SelectItem> getPrioridades() {
        return prioridades;
    }

    /**
     * @param prioridades
     *            the prioridades to set
     */
    public final void setPrioridades(List<SelectItem> prioridades) {
        this.prioridades = prioridades;
    }

    /**
     * @return the asignaciones
     */
    public final List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public final void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the asigSelected
     */
    public final AsignacionesSPDTO[] getAsigSelected() {
        return asigSelected;
    }

    /**
     * @param asigSelected
     *            the asigSelected to set
     */
    public final void setAsigSelected(AsignacionesSPDTO[] asigSelected) {
        this.asigSelected = asigSelected;
    }

    /**
     * @return the dto
     */
    public final AsistenteCLDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(AsistenteCLDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the alta
     */
    public final boolean isAlta() {
        return alta;
    }

    /**
     * @param alta
     *            the alta to set
     */
    public final void setAlta(boolean alta) {
        this.alta = alta;
    }

    public final ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    public final List<SelectItem> getTipos() {
        return tipos;
    }

    public final void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public final void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

}
