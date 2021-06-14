package es.gossan.gosbilling.instalacion.acciones.clientes;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteIncidenciaMKDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.instalacion.acciones.AccionGenerica;
import es.gossan.gosbilling.instalacion.acciones.TipoAccionEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public abstract class BasicAccionBajaAbonado extends AccionGenerica {

    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    public void realizarAccionGenerica(AbonadosCCDTO dto, TipoAccionEnum tac) throws RuleException, BusinessException {

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            List<PaqueteIncidenciaMKDTO> list = paqueteIncidenciaMKBusiness
                    .find(new PaqueteIncidenciaMKDTO().setIdObject(dto.getPaquete().getId()).setIndAccionObject(tac.getValor()));
            if (list != null) {
                dto.setNotificaciones(new ArrayList<>());
                for (PaqueteIncidenciaMKDTO item : list) {
                    IncidenciasPasosSPDTO ipasos = new IncidenciasPasosSPDTO();
                    ipasos.setIncidencia(new IncidenciasSPDTO());
                    ipasos.getIncidencia().setAbonado(dto);
                    ipasos.getIncidencia().setCliente(dto.getCliente());

                    ipasos.setEstado(new EstadosSPDTO(item.getCodEstado()));
                    ipasos.setTrabajo(new TrabajosSPDTO(item.getCodTrabajo()));
                    ipasos.setPrioridad(new PrioridadesSPDTO(item.getCodPrioridad()));
                    ipasos.setTipo(new TiposSPDTO(item.getCodTipo()));
                    ipasos.setResultadoFinal(new ResultadoFinalSPDTO(item.getCodEstado(), null));
                    if (!StringUtils.isBlank(item.getAsignaciones())) {
                        ipasos.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                        for (String s : StringUtils.split(item.getAsignaciones(), ",")) {
                            try {
                                ipasos.getAsignaciones().add(asignacionesSPBusiness.findById(new AsignacionesSPDTO(Long.parseLong(s))));
                            } catch (Exception e) {
                            }
                        }
                    }
                    incidenciasPasosSPBusiness.create(ipasos);
                    dto.getNotificaciones().add(ipasos);
                    // incidenciasPasosSPBusiness.lanzarNotificaciones(ipasos);
                }
            }
        }
    }

    public IPaqueteIncidenciaMKBusiness getPaqueteIncidenciaMKBusiness() {
        return paqueteIncidenciaMKBusiness;
    }

    public void setPaqueteIncidenciaMKBusiness(IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness) {
        this.paqueteIncidenciaMKBusiness = paqueteIncidenciaMKBusiness;
    }

    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public final IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

}
