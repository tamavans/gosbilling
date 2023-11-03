package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class NumSerieBIDTO extends BasicDTO {

    private static final long serialVersionUID = 8533736282490542680L;

    private Integer indVisible;
    private EmpresaBIDTO empresa;
    private Integer indInmediataVisible;
    private String aliasPaymefy;

    public NumSerieBIDTO() {
    }

    public NumSerieBIDTO(Long id) {
        this.setId(id);
    }

    public EmpresaBIDTO getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaBIDTO empresa) {
        this.empresa = empresa;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public Integer getIndInmediataVisible() {
        return indInmediataVisible;
    }

    public void setIndInmediataVisible(Integer indInmediataVisible) {
        this.indInmediataVisible = indInmediataVisible;
    }

    // Encapsulacion para trabajar desde JSF.
    public void setBindVisible(boolean visible) {
        indVisible = (visible) ? 1 : 0;
    }

    public boolean isBindVisible() {
        return (indVisible != null && indVisible.intValue() == 1);
    }

    // Encapsulacion para trabajar desde JSF.
    public void setBindInmediataVisible(boolean visible) {
        indInmediataVisible = (visible) ? 1 : 0;
    }

    public boolean isBindInmediataVisible() {
        return (indInmediataVisible != null && indInmediataVisible.intValue() == 1);
    }

    public String getAliasPaymefy() {
        return aliasPaymefy;
    }

    public void setAliasPaymefy(String aliasPaymefy) {
        this.aliasPaymefy = aliasPaymefy;
    }

}
