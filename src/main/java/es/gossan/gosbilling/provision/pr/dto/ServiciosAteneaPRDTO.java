package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServiciosAteneaPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -4638672162314044507L;

    private Long codServicio;
    private String codAtenea;
    private Integer indTipo;

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public String getCodAtenea() {
        return codAtenea;
    }

    public void setCodAtenea(String codAtenea) {
        this.codAtenea = codAtenea;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

}
