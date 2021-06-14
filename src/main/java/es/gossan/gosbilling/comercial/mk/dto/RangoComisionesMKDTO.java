package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class RangoComisionesMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -1800303753645582977L;
    // id --> COD_RANGO
    private PlanComisionesMKDTO plan;
    private PaquetesMKDTO paquete;
    private ServiciosMKDTO servicio;
    private Long numMin;
    private Long numMax;
    private Double numImporte;
    private Integer indTipo;

    public RangoComisionesMKDTO() {
    }

    public RangoComisionesMKDTO(PlanComisionesMKDTO plan) {
        this.plan = plan;
    }

    public PlanComisionesMKDTO getPlan() {
        return plan;
    }

    public void setPlan(PlanComisionesMKDTO plan) {
        this.plan = plan;
    }

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public ServiciosMKDTO getServicio() {
        return servicio;
    }

    public void setServicio(ServiciosMKDTO servicio) {
        this.servicio = servicio;
    }

    public Long getNumMin() {
        return numMin;
    }

    public void setNumMin(Long numMin) {
        this.numMin = numMin;
    }

    public Long getNumMax() {
        return numMax;
    }

    public void setNumMax(Long numMax) {
        this.numMax = numMax;
    }

    public Double getNumImporte() {
        return numImporte;
    }

    public void setNumImporte(Double numImporte) {
        this.numImporte = numImporte;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

}