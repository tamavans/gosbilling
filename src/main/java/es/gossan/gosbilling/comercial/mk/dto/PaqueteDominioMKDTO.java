package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class PaqueteDominioMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 7015750649494024363L;

    private PaquetesMKDTO paquete;
    private Long dominio;

    public final PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public final void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public final Long getDominio() {
        return dominio;
    }

    public final void setDominio(Long dominio) {
        this.dominio = dominio;
    }
}
