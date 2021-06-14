package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

public class GRPServicioConceptoDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1710958867835059222L;

    private ConceptosBIDTO concepto; // Codigo de concepto PK y FK BI_CONCEPTOS
    private GRPServicioBIDTO grupoServicio; // Codigo de Grupo de servicio asignado
    private Long codSec; // Para romprer y generar historico de esta tabla
    private Date fecDesde;
    private Date fecHasta;

    // filtro sólo para busquedas find
    private Boolean sinFecHasta = null;

    public GRPServicioConceptoDTO() {
    }

    public GRPServicioConceptoDTO setSinFechaObject(Boolean sinFecha) {
        this.sinFecHasta = sinFecha;
        return this;
    }

    public GRPServicioConceptoDTO setIDConceptoObject(Long codConcepto) {
        this.setConcepto(new ConceptosBIDTO(codConcepto));
        return this;
    }

    /**
     * @return the conceptos
     */
    public ConceptosBIDTO getConcepto() {
        return concepto;
    }

    /**
     * @param conceptos
     *            the conceptos to set
     */
    public void setConcepto(ConceptosBIDTO concepto) {
        this.concepto = concepto;
    }

    /**
     * @return the grupoServicio
     */
    public GRPServicioBIDTO getGrupoServicio() {
        return grupoServicio;
    }

    /**
     * @param grupoServicio
     *            the grupoServicio to set
     */
    public void setGrupoServicio(GRPServicioBIDTO grupoServicio) {
        this.grupoServicio = grupoServicio;
    }

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return codSec;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the activo
     */
    public boolean isActivo() {
        if (fecDesde != null) {
            if (fecHasta != null) {
                return UtilsEnum.instance.compararFechas(new Date(), fecDesde) >= 0 && UtilsEnum.instance.compararFechas(new Date(), fecHasta) <= 0;
            } else {
                return UtilsEnum.instance.compararFechas(new Date(), fecDesde) >= 0;
            }
        }
        return false;
    }

    /**
     * @param activo
     *            the activo to set
     */
    public void setActivo(boolean activo) {
        // dummy
    }

    public Boolean getSinFecHasta() {
        return sinFecHasta;
    }

    public void setSinFecHasta(Boolean sinFecHasta) {
        this.sinFecHasta = sinFecHasta;
    }

}