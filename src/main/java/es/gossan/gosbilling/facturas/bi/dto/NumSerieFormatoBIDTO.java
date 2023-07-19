package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;

public class NumSerieFormatoBIDTO extends BasicDTO {

    private static final long serialVersionUID = 5714012963578114935L;

    private NumSerieBIDTO numSerie;

    private TipoDocumentoEnum tipo;

    private Long codNumFactura;

    private Integer indReinicio;

    public NumSerieFormatoBIDTO() {
    }

    public NumSerieFormatoBIDTO(Long id) {
        this.setId(id);
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

    public TipoDocumentoEnum getTipo() {
        return tipo;
    }

    public void setTipo(TipoDocumentoEnum tipo) {
        this.tipo = tipo;
    }

    public Long getIndTipo() {
        return (tipo != null) ? tipo.getId() : null;
    }

    public void setIndTipo(Long indTipo) {
        tipo = TipoDocumentoEnum.inverse(indTipo);
    }

    public Long getCodNumFactura() {
        return codNumFactura;
    }

    public void setCodNumFactura(Long codNumFactura) {
        this.codNumFactura = codNumFactura;
    }

    public Integer getIndReinicio() {
        return indReinicio;
    }

    public void setIndReinicio(Integer indReinicio) {
        this.indReinicio = indReinicio;
    }

    // Encapsulacion para trabajar desde JSF.
    public void setBindReinicio(boolean reinicio) {
        indReinicio = (reinicio) ? 1 : 0;
    }

    public boolean isBindReinicio() {
        return (indReinicio != null && indReinicio.intValue() == 1);
    }
}
