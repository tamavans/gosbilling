package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

public class PTarifDTarifServiciosRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 2807966635207695187L;
    /**
     * id --> COD_PTARIF_DTARIF_SERVICIOS
     * 
     * name --> No usado
     */
    private PaquetesMKDTO paqueteMKDTO;
    private ServiciosMKDTO servicioMKDTO;
    private PlanTarifRADTO planTarifarioRADTO;
    private PatDescuLlamMKRADTO patronDescuentoMKRADTO;
    private Boolean servicioMKDTOFilterNull = false; // Establece que cuando servicioMKDTO o el id del objeto sea Null se filtre en los where por el
                                                     // valor nulo

    public PTarifDTarifServiciosRADTO() {
    }

    public PTarifDTarifServiciosRADTO(PaquetesMKDTO paqueteMKDTO) {
        this.paqueteMKDTO = paqueteMKDTO;
    }

    public final PaquetesMKDTO getPaqueteMKDTO() {
        return paqueteMKDTO;
    }

    public final ServiciosMKDTO getServicioMKDTO() {
        return servicioMKDTO;
    }

    public final PlanTarifRADTO getPlanTarifarioRADTO() {
        return planTarifarioRADTO;
    }

    public final PatDescuLlamMKRADTO getPatronDescuentoMKRADTO() {
        return patronDescuentoMKRADTO;
    }

    public final void setPaqueteMKDTO(PaquetesMKDTO paqueteMKDTO) {
        this.paqueteMKDTO = paqueteMKDTO;
    }

    public final void setServicioMKDTO(ServiciosMKDTO servicioMKDTO) {
        this.servicioMKDTO = servicioMKDTO;
    }

    public final void setPlanTarifarioRADTO(PlanTarifRADTO planTarifarioRADTO) {
        this.planTarifarioRADTO = planTarifarioRADTO;
    }

    public final void setPatronDescuentoMKRADTO(PatDescuLlamMKRADTO patronDescuentoMKRADTO) {
        this.patronDescuentoMKRADTO = patronDescuentoMKRADTO;
    }

    public final Boolean getServicioMKDTOFilterNull() {
        return servicioMKDTOFilterNull;
    }

    public final void setServicioMKDTOFilterNull(Boolean servicioMKDTOFilterNull) {
        this.servicioMKDTOFilterNull = servicioMKDTOFilterNull;
    }
}