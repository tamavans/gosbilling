package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.incidencias.sp.bean.TipoAtributosIncidencias;

public class IncidenciasAtributosMastSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1654030638585744671L;

    private Long codTipoIncidencia;

    private Integer indObligatorio;
    private Integer indVisible;
    private Integer indTipo;
    private String txtValores;
    // para el tipo combo
    private List<SelectItem> valores = null;

    private String codItextAcroforms;

    public IncidenciasAtributosMastSPDTO() {
    }

    public IncidenciasAtributosMastSPDTO(Long id) {
        super.setId(id);
    }

    public IncidenciasAtributosMastSPDTO setTipoIncidenciaObject(Long codTipoIncidencia) {
        this.codTipoIncidencia = codTipoIncidencia;
        return this;
    }

    public boolean isBindObligatorio() {
        return indObligatorio != null && indObligatorio.intValue() == 1;
    }

    public void setBindObligatorio(boolean bindObligatorio) {
        this.indObligatorio = (bindObligatorio) ? 1 : 0;
    }

    public boolean isBindVisible() {
        return indVisible != null && indVisible.intValue() == 1;
    }

    public void setBindVisible(boolean bindVisible) {
        this.indVisible = (bindVisible) ? 1 : 0;
    }

    /**
     * @return the valores
     */
    public final List<SelectItem> getValores() {
        if (valores == null && !StringUtils.isBlank(txtValores)) {
            if (indTipo != null && indTipo == TipoAtributosIncidencias.COMBO.getValor()) {
                valores = new ArrayList<SelectItem>();
                for (String ele : StringUtils.split(txtValores, ":")) {
                    valores.add(new SelectItem(ele, ele));
                }
            }
        }
        return valores;
    }

    /**
     * @param valores
     *            the valores to set
     */
    public final void setValores(List<SelectItem> valores) {
        this.valores = valores;
    }

    /**
     * @return the indTipo
     */
    public final Integer getIndTipo() {
        return indTipo;
    }

    /**
     * @param indTipo
     *            the indTipo to set
     */
    public final void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    /**
     * @return the codTipoIncidencia
     */
    public final Long getCodTipoIncidencia() {
        return codTipoIncidencia;
    }

    /**
     * @param codTipoIncidencia
     *            the codTipoIncidencia to set
     */
    public final void setCodTipoIncidencia(Long codTipoIncidencia) {
        this.codTipoIncidencia = codTipoIncidencia;
    }

    /**
     * @return the codItextAcroforms
     */
    public final String getCodItextAcroforms() {
        return codItextAcroforms;
    }

    /**
     * @param codItextAcroforms
     *            the codItextAcroforms to set
     */
    public final void setCodItextAcroforms(String codItextAcroforms) {
        this.codItextAcroforms = codItextAcroforms;
    }

    public Integer getIndObligatorio() {
        return indObligatorio;
    }

    public void setIndObligatorio(Integer indObligatorio) {
        this.indObligatorio = indObligatorio;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public String getTxtValores() {
        return txtValores;
    }

    public void setTxtValores(String txtValores) {
        this.txtValores = txtValores;
    }

}