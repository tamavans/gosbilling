package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class PaqueteAgrupacionesMKDTO extends BasicDTO {

    /**
     * serial UID
     */
    private static final long serialVersionUID = -4661944780771703699L;

    private PaquetesMKDTO paquete;
    private AgrupacionesMKDTO agrupacion;

    public PaqueteAgrupacionesMKDTO() {
    }

    public PaqueteAgrupacionesMKDTO(Long idPaquete, Long idAgrupacion) {
        paquete = new PaquetesMKDTO(idPaquete);
        agrupacion = new AgrupacionesMKDTO(idAgrupacion, null);
    }

    public PaqueteAgrupacionesMKDTO(PaquetesMKDTO paquete, AgrupacionesMKDTO agrupacion) {
        this.paquete = paquete;
        this.agrupacion = agrupacion;
    }

    /**
     * @return the paquete
     */
    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the agrupacion
     */
    public AgrupacionesMKDTO getAgrupacion() {
        return agrupacion;
    }

    /**
     * @param agrupacion
     *            the agrupacion to set
     */
    public void setAgrupacion(AgrupacionesMKDTO agrupacion) {
        this.agrupacion = agrupacion;
    }

}