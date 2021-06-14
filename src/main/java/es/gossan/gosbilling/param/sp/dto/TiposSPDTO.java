package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class TiposSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5081303153788047626L;

    private Integer finalizarSinDocumentos;

    /**
     * XDefecto
     */
    public TiposSPDTO() {
        this(null, null, null);
    }

    public TiposSPDTO(Long id) {
        this(id, null, null);
    }

    public TiposSPDTO(Long id, String name, String description) {
        setId(id);
        setName(name);
        setDescription(description);
        setFinalizarSinDocumentos(null);
    }

    /**
     * mapping mybatis
     */
    public TiposSPDTO(Long id, String name, String description, Integer finalizarSinDocumentos) {
        setId(id);
        setName(name);
        setDescription(description);
        setFinalizarSinDocumentos(finalizarSinDocumentos);
    }

    public String getDescriptionHTML() {
        if (getDescription() == null)
            return null;
        return getDescription().replaceAll("\\n", "<br />");
    }

    public Integer getFinalizarSinDocumentos() {
        return finalizarSinDocumentos;
    }

    public void setFinalizarSinDocumentos(Integer finalizarSinDocumentos) {
        this.finalizarSinDocumentos = finalizarSinDocumentos;
    }

    public Boolean getbFinalizarSinDocumentos() {
        return finalizarSinDocumentos != null && finalizarSinDocumentos.intValue() == 1;
    }

    public void setbFinalizarSinDocumentos(Boolean bFinalizarSinDocumentos) {
        this.finalizarSinDocumentos = bFinalizarSinDocumentos != null && bFinalizarSinDocumentos ? 1 : 0;
    }

}
