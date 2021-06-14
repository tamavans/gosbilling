package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

public class ResultadoFinalSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -82516127269130545L;

    /**
     * COD_RESULTADO --> id
     * 
     * TXT_DESCRIPCION --> name; char: 250max.
     */

    private List<TiposSPDTO> tipos = null;

    public ResultadoFinalSPDTO() {
    }

    public ResultadoFinalSPDTO(Long id, String name) {
        super();
        this.setId(id);
        this.setName(name);
    }

    public List<TiposSPDTO> getTipos() {
        return tipos;
    }

    public void setTipos(List<TiposSPDTO> tipos) {
        this.tipos = tipos;
    }

}