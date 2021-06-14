package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class RelTipoTrabajoSPDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3155420572641973776L;

    private TiposSPDTO tipo;
    private TrabajosSPDTO trabajo;

    public RelTipoTrabajoSPDTO() {
    }

    public RelTipoTrabajoSPDTO(TiposSPDTO tipo, TrabajosSPDTO trabajo) {
        this.tipo = tipo;
        this.trabajo = trabajo;
    }

    public TiposSPDTO getTipo() {
        return tipo;
    }

    public void setTipo(TiposSPDTO tipo) {
        this.tipo = tipo;
    }

    public TrabajosSPDTO getTrabajo() {
        return trabajo;
    }

    public void setTrabajo(TrabajosSPDTO trabajo) {
        this.trabajo = trabajo;
    }

}
