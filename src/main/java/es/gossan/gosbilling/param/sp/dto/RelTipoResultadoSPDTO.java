package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;

public class RelTipoResultadoSPDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3155420572641973776L;

    private TiposSPDTO tipo;
    private ResultadoFinalSPDTO resultado;

    public RelTipoResultadoSPDTO() {
    }

    public RelTipoResultadoSPDTO(TiposSPDTO tipo, ResultadoFinalSPDTO resultado) {
        this.tipo = tipo;
        this.resultado = resultado;
    }

    public TiposSPDTO getTipo() {
        return tipo;
    }

    public void setTipo(TiposSPDTO tipo) {
        this.tipo = tipo;
    }

    public ResultadoFinalSPDTO getResultado() {
        return resultado;
    }

    public void setResultado(ResultadoFinalSPDTO resultado) {
        this.resultado = resultado;
    }

}
