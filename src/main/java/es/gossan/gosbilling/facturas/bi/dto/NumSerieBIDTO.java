package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class NumSerieBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8533736282490542680L;

    private Integer indVisible;

    private EmpresaBIDTO empresa;

    private Integer indInmediataVisible;

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public EmpresaBIDTO getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaBIDTO empresa) {
        this.empresa = empresa;
    }

    public Integer getIndInmediataVisible() {
        return indInmediataVisible;
    }

    public void setIndInmediataVisible(Integer indInmediataVisible) {
        this.indInmediataVisible = indInmediataVisible;
    }

}
