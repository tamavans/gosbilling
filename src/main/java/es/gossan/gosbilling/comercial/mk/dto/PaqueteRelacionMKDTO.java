package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class PaqueteRelacionMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -1716260744831565902L;

    private Long codPaqueteRelacion;

    public PaqueteRelacionMKDTO() {
    }

    public PaqueteRelacionMKDTO(Long codPaquete) {
        setId(codPaquete);
    }

    public PaqueteRelacionMKDTO(Long codPaquete, Long codPaqueteRelacion) {
        setId(codPaquete);
        this.codPaqueteRelacion = codPaqueteRelacion;
    }

    public void setCodPaquete(Long codPaquete) {
        this.setId(codPaquete);
    }

    public Long getCodPaquete() {
        return this.getId();
    }

    public Long getCodPaqueteRelacion() {
        return codPaqueteRelacion;
    }

    public void setCodPaqueteRelacion(Long codPaqueteRelacion) {
        this.codPaqueteRelacion = codPaqueteRelacion;
    }

}
