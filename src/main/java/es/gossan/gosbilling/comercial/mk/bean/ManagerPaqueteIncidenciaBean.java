package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteIncidenciaMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.instalacion.acciones.TipoAccionEnum;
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
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class ManagerPaqueteIncidenciaBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -5553122193236208133L;

    private static final Logger logger = Logger.getLogger(ManagerPaqueteIncidenciaBean.class);

    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IResultadoFinalSPBusiness resultadoFinalSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    private List<PaquetesMKDTO> paquetes;
    private List<SelectItem> acciones;
    private List<PrioridadesSPDTO> prioridades;
    private List<TiposSPDTO> tipos;
    private List<EstadosSPDTO> estados;
    private List<TrabajosSPDTO> trabajos;
    private List<ResultadoFinalSPDTO> resultados;
    private List<AsignacionesSPDTO> asignaciones;
    private Map<Long, AsignacionesSPDTO> mapAsig;
    private Long[] asignacionesSelected;

    private List<PaqueteIncidenciaMKDTO> list = null;
    private PaqueteIncidenciaMKDTO dto = null;
    private PaqueteIncidenciaMKDTO elimin = null;
    private List<PaquetesMKDTO> paquetestodos = null;

    public ManagerPaqueteIncidenciaBean() {
    }

    @Override
    public void init() {
        try {
            dto = new PaqueteIncidenciaMKDTO();

            // paquetes = paquetesMKBusiness.find(new PaquetesMKDTO(null, null, null, null, null, 1));
            paquetestodos = paquetesMKBusiness.findAll(null);
            if (paquetestodos != null) {
                paquetes = new ArrayList<>();
                for (PaquetesMKDTO p : paquetestodos)
                    if (p.getIndMostrar() != null && p.getIndMostrar().intValue() == 1)
                        paquetes.add(p);
            }
            prioridades = prioridadesSPBusiness.findAll(null);
            tipos = tiposSPBusiness.findAll(null);
            estados = estadosSPBusiness.findAll(null);
            trabajos = trabajosSPBusiness.findAll(null);
            resultados = resultadoFinalSPBusiness.findAll(null);
            asignaciones = asignacionesSPBusiness.findAll(null);

            mapAsig = new HashMap<>();
            if (asignaciones != null) {
                for (AsignacionesSPDTO i : asignaciones) {
                    mapAsig.put(i.getId(), i);
                }
            }

            acciones = new ArrayList<>();
            for (TipoAccionEnum item : TipoAccionEnum.values()) {
                acciones.add(new SelectItem(item.getValor(), item.name()));
            }

            list = paqueteIncidenciaMKBusiness.findAll(null);

            if (list != null && !list.isEmpty()) {
                for (PaqueteIncidenciaMKDTO p : list) {
                    recuperarNombreAsignaciones(p);
                }
            }
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void crear(ActionEvent evt) {
        try {
            boolean valido = true;
            if (list != null && !list.isEmpty()) {
                for (PaqueteIncidenciaMKDTO p : list) {
                    if (((p.getId() == null && dto.getId() == null) || (p.getId() != null && dto.getId() != null && p.getId().equals(dto.getId())))
                            && p.getIndAccion().equals(dto.getIndAccion())

                            // && UtilsEnum.instance.equalsObject(dto.getCodEstado(), p.getCodEstado())
                            // && UtilsEnum.instance.equalsObject(dto.getCodPrioridad(), p.getCodPrioridad())
                            // && UtilsEnum.instance.equalsObject(dto.getCodResultado(), p.getCodResultado())
                            && UtilsEnum.instance.equalsObject(dto.getCodTipo(), p.getCodTipo())
                            && UtilsEnum.instance.equalsObject(dto.getCodTrabajo(), p.getCodTrabajo())) {
                        valido = false;
                        break;
                    }
                }
            }
            if (valido) {
                dto.setAsignaciones("");
                if (asignacionesSelected != null && asignacionesSelected.length > 0) {
                    StringBuilder sbuild = new StringBuilder();
                    for (Long asig : asignacionesSelected) {
                        sbuild.append(",").append(asig);
                        // Atencion!! en la query para borrar asignaciones se busca siguiendo este patron
                    }
                    dto.setAsignaciones(sbuild.toString().substring(1));
                }

                paqueteIncidenciaMKBusiness.create(dto);
                recuperarNombreAsignaciones(dto);
                list.add(dto);
                dto = new PaqueteIncidenciaMKDTO();
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PAQUETE_INCIDENCIA_VALIDAR_PK)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void recuperarNombreAsignaciones(PaqueteIncidenciaMKDTO item) {
        if (!StringUtils.isBlank(item.getAsignaciones())) {
            String[] sid = StringUtils.split(item.getAsignaciones(), ",");
            if (sid != null) {
                Long l = null;
                StringBuilder sbBuilder = new StringBuilder();
                for (String s : sid) {
                    l = Long.parseLong(StringUtils.trim(s));
                    if (mapAsig.containsKey(l)) {
                        sbBuilder.append(", ").append(mapAsig.get(l).getName());
                    }
                }
                item.setAsignaciones(sbBuilder.toString().substring(2));
            }
        }
    }

    public void prepararEliminar(ActionEvent evt) {
        elimin = (PaqueteIncidenciaMKDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void eliminar(ActionEvent evt) {
        if (elimin != null) {
            try {
                paqueteIncidenciaMKBusiness.delete(elimin);
                list.remove(elimin);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        }
        elimin = null;
    }

    public IPaqueteIncidenciaMKBusiness getPaqueteIncidenciaMKBusiness() {
        return paqueteIncidenciaMKBusiness;
    }

    public void setPaqueteIncidenciaMKBusiness(IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness) {
        this.paqueteIncidenciaMKBusiness = paqueteIncidenciaMKBusiness;
    }

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    public IResultadoFinalSPBusiness getResultadoFinalSPBusiness() {
        return resultadoFinalSPBusiness;
    }

    public void setResultadoFinalSPBusiness(IResultadoFinalSPBusiness resultadoFinalSPBusiness) {
        this.resultadoFinalSPBusiness = resultadoFinalSPBusiness;
    }

    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public List<PaquetesMKDTO> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<PaquetesMKDTO> paquetes) {
        this.paquetes = paquetes;
    }

    public List<SelectItem> getAcciones() {
        return acciones;
    }

    public void setAcciones(List<SelectItem> acciones) {
        this.acciones = acciones;
    }

    public List<PrioridadesSPDTO> getPrioridades() {
        return prioridades;
    }

    public void setPrioridades(List<PrioridadesSPDTO> prioridades) {
        this.prioridades = prioridades;
    }

    public List<TiposSPDTO> getTipos() {
        return tipos;
    }

    public void setTipos(List<TiposSPDTO> tipos) {
        this.tipos = tipos;
    }

    public List<EstadosSPDTO> getEstados() {
        return estados;
    }

    public void setEstados(List<EstadosSPDTO> estados) {
        this.estados = estados;
    }

    public List<TrabajosSPDTO> getTrabajos() {
        return trabajos;
    }

    public void setTrabajos(List<TrabajosSPDTO> trabajos) {
        this.trabajos = trabajos;
    }

    public List<ResultadoFinalSPDTO> getResultados() {
        return resultados;
    }

    public void setResultados(List<ResultadoFinalSPDTO> resultados) {
        this.resultados = resultados;
    }

    public List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    public void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    public List<PaqueteIncidenciaMKDTO> getList() {
        return list;
    }

    public void setList(List<PaqueteIncidenciaMKDTO> list) {
        this.list = list;
    }

    public PaqueteIncidenciaMKDTO getDto() {
        return dto;
    }

    public void setDto(PaqueteIncidenciaMKDTO dto) {
        this.dto = dto;
    }

    public Long[] getAsignacionesSelected() {
        return asignacionesSelected;
    }

    public void setAsignacionesSelected(Long[] asignacionesSelected) {
        this.asignacionesSelected = asignacionesSelected;
    }

    public List<PaquetesMKDTO> getPaquetestodos() {
        return paquetestodos;
    }

    public void setPaquetestodos(List<PaquetesMKDTO> paquetestodos) {
        this.paquetestodos = paquetestodos;
    }

}
