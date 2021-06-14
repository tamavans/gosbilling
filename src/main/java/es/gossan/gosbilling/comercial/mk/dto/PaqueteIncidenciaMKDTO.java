package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class PaqueteIncidenciaMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 4179971253443243743L;

    /**
     * COD_PAQUETE --> id
     * 
     */
    private Long codEstado;
    private Long codTrabajo;
    private Long codPrioridad;
    private Long codResultado;
    private Long codTipo;
    private String asignaciones;
    private Integer indAccion;

    public PaqueteIncidenciaMKDTO() {
    }

    public PaqueteIncidenciaMKDTO setIdObject(Long id) {
        super.setId(id);
        return this;
    }

    public PaqueteIncidenciaMKDTO setIndAccionObject(Integer indAccion) {
        this.indAccion = indAccion;
        return this;
    }

    public Long getCodEstado() {
        return codEstado;
    }

    public void setCodEstado(Long codEstado) {
        this.codEstado = codEstado;
    }

    public Long getCodTrabajo() {
        return codTrabajo;
    }

    public void setCodTrabajo(Long codTrabajo) {
        this.codTrabajo = codTrabajo;
    }

    public Long getCodPrioridad() {
        return codPrioridad;
    }

    public void setCodPrioridad(Long codPrioridad) {
        this.codPrioridad = codPrioridad;
    }

    public Long getCodResultado() {
        return codResultado;
    }

    public void setCodResultado(Long codResultado) {
        this.codResultado = codResultado;
    }

    public Long getCodTipo() {
        return codTipo;
    }

    public void setCodTipo(Long codTipo) {
        this.codTipo = codTipo;
    }

    public String getAsignaciones() {
        return asignaciones;
    }

    public void setAsignaciones(String asignaciones) {
        this.asignaciones = asignaciones;
    }

    public Integer getIndAccion() {
        return indAccion;
    }

    public void setIndAccion(Integer indAccion) {
        this.indAccion = indAccion;
    }

}
