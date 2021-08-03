package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class PenalizacionCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1184864337545587506L;
    public static final int DUR_DIAS = 0;
    public static final int DUR_MESES = 1;

    private Date fecIntro;
    private Double numImporte;
    private Long numDuracion;
    private Long codConcepto;
    private Integer indTipo; // tipo de duración 0 dias ; 1 meses
    private Integer indVisible; // 0 invisible ; 1 visible

    public PenalizacionCCDTO() {
    }

    public PenalizacionCCDTO(Long id) {
        super.setId(id);
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public Double getNumImporte() {
        return numImporte;
    }

    public void setNumImporte(Double numImporte) {
        this.numImporte = numImporte;
    }

    public Long getNumDuracion() {
        return numDuracion;
    }

    public void setNumDuracion(Long numDuracion) {
        this.numDuracion = numDuracion;
    }

    public Long getCodConcepto() {
        return codConcepto;
    }

    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

}
