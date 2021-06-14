package es.gossan.gosbilling.incidencias.sp.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.incidencias.sp.business.IPlantillaIncidenciaSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.PlanIncAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class EditarPlantillaIncidenciaPopup extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2678830191127353426L;
    private static final Logger logger = Logger.getLogger(EditarPlantillaIncidenciaPopup.class);

    private IEstadosSPBusiness estadosSPBusiness;
    private IResultadoFinalSPBusiness resultadoFinalSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;

    private CallBackAction callBackGuardar;

    private List<SelectItem> estados;
    private List<SelectItem> trabajos;
    private List<SelectItem> prioridades;
    private List<SelectItem> tipos;
    private List<SelectItem> resultados;
    private List<AsignacionesSPDTO> asignaciones;
    private AsignacionesSPDTO[] asigSelected;

    private PlantillaIncidenciaSPDTO dto = null;

    private boolean visible = false;

    @Override
    public void init() {
        try {
            dto = new PlantillaIncidenciaSPDTO();
            dto.setEstado(new EstadosSPDTO());
            dto.setResultado(new ResultadoFinalSPDTO());
            dto.setPrioridad(new PrioridadesSPDTO());
            dto.setTipo(new TiposSPDTO());
            dto.setTrabajo(new TrabajosSPDTO());

            estados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
            trabajos = UtilsEnum.instance.parser2SelectItem(trabajosSPBusiness.findAll(null));
            prioridades = UtilsEnum.instance.parser2SelectItem(prioridadesSPBusiness.findAll(null));
            tipos = UtilsEnum.instance.parser2SelectItem(tiposSPBusiness.findAll(null));
            resultados = UtilsEnum.instance.parser2SelectItem(resultadoFinalSPBusiness.findAll(null));
            asignaciones = asignacionesSPBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private String buscarLabel(Long valor, List<SelectItem> lista) {
        String retorno = "";

        for (SelectItem item : lista) {
            if (item.getValue() == valor) {
                retorno = item.getLabel();
                break;
            }
        }

        return retorno;
    }

    public void show() {
        this.visible = true;
    }

    /*
     * TODO Crea/Edita el asistente.
     * 
     * @return
     */
    public void guardar(ActionEvent event) {
        List<PlanIncAsignacionesSPDTO> planIncAsignaciones = new ArrayList<PlanIncAsignacionesSPDTO>();

        dto.setEstadoNombre(buscarLabel(dto.getEstado().getId(), estados));
        dto.setResultadoNombre(buscarLabel(dto.getResultado().getId(), resultados));
        dto.setTrabajoNombre(buscarLabel(dto.getTrabajo().getId(), trabajos));
        dto.setPrioridadNombre(buscarLabel(dto.getPrioridad().getId(), prioridades));
        dto.setTipoNombre(buscarLabel(dto.getTipo().getId(), tipos));

        if (this.asigSelected != null && this.asigSelected.length > 0) {
            for (AsignacionesSPDTO item : asigSelected) {
                planIncAsignaciones.add((new PlanIncAsignacionesSPDTO()).setAsignacionObject(item));
            }

            dto.setAsignaciones(planIncAsignaciones);
        } else {
            dto.setAsignaciones(null);
        }

        this.visible = false;

        if (this.callBackGuardar != null) {
            callBackGuardar.action();
        }

    }

    public void cancelar(ActionEvent event) {
        this.visible = false;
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
    public final PlantillaIncidenciaSPDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(PlantillaIncidenciaSPDTO dto) {
        this.dto = dto;

        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            List<AsignacionesSPDTO> elist = new ArrayList<AsignacionesSPDTO>();
            for (PlanIncAsignacionesSPDTO item : dto.getAsignaciones()) {
                elist.add(item.getAsignacion());
            }
            asigSelected = elist.toArray(new AsignacionesSPDTO[] {});
        } else {
            asigSelected = new AsignacionesSPDTO[] {};
        }

        if (dto.getResultado() == null) {
            dto.setResultado(new ResultadoFinalSPDTO());
        }

        if (dto.getEstado() == null) {
            dto.setEstado(new EstadosSPDTO());
        }

        if (dto.getPrioridad() == null) {
            dto.setPrioridad(new PrioridadesSPDTO());
        }

        if (dto.getTipo() == null) {
            dto.setTipo(new TiposSPDTO());
        }

        if (dto.getTrabajo() == null) {
            dto.setTrabajo(new TrabajosSPDTO());
        }
    }

    public final boolean isVisible() {
        return visible;
    }

    public final void setVisible(boolean visible) {
        this.visible = visible;
    }

    public final List<SelectItem> getEstados() {
        return estados;
    }

    public final void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

    public final IPlantillaIncidenciaSPBusiness getPlantillaIncidenciaSPBusiness() {
        return plantillaIncidenciaSPBusiness;
    }

    public final void setPlantillaIncidenciaSPBusiness(IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness) {
        this.plantillaIncidenciaSPBusiness = plantillaIncidenciaSPBusiness;
    }

    public final IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    public final void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    public final ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    public final IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    public final ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    public final List<SelectItem> getTrabajos() {
        return trabajos;
    }

    public final List<SelectItem> getPrioridades() {
        return prioridades;
    }

    public final List<SelectItem> getTipos() {
        return tipos;
    }

    public final void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    public final void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    public final void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public final void setTrabajos(List<SelectItem> trabajos) {
        this.trabajos = trabajos;
    }

    public final void setPrioridades(List<SelectItem> prioridades) {
        this.prioridades = prioridades;
    }

    public final void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

    public final CallBackAction getCallBackGuardar() {
        return callBackGuardar;
    }

    public final void setCallBackGuardar(CallBackAction callBackGuardar) {
        this.callBackGuardar = callBackGuardar;
    }
}
