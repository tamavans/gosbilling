package es.gossan.gosbilling.param.sp.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class TrabajosSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1992339537451883441L;

    /**
     * Prioridad para mostrar en los listados.
     */
    private Integer order;

    /**
     * timepo predefindo
     */
    private Integer presetTime;

    private List<TiposSPDTO> tipos;

    /**
     * Trabajos SPDTO.
     */
    public TrabajosSPDTO() {
    }

    public TrabajosSPDTO(Long id) {
        this(id, null, null, null);
    }

    /***
     * Mapping mybatis
     */
    public TrabajosSPDTO(Long id, String name, Integer order, Integer presetTime) {
        this.setId(id);
        this.setName(name);
        this.order = order;
        this.presetTime = presetTime;
    }

    /**
     * @return the order
     */
    public Integer getOrder() {
        return order;
    }

    /**
     * @param order
     *            the order to set
     */
    public void setOrder(Integer order) {
        this.order = order;
    }

    /**
     * @return the presetTime
     */
    public Integer getPresetTime() {
        return presetTime;
    }

    /**
     * @param presetTime
     *            the presetTime to set
     */
    public void setPresetTime(Integer presetTime) {
        this.presetTime = presetTime;
    }

    public List<TiposSPDTO> getTipos() {
        return tipos;
    }

    public void setTipos(List<TiposSPDTO> tipos) {
        this.tipos = tipos;
    }

}
