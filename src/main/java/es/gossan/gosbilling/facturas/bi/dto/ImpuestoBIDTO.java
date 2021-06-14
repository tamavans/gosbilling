package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class ImpuestoBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5249211069042428646L;

    private Long codCatImpositiva; // COD_CATIMPOSITIVA NUMBER(10,0)
    private Long codConcepto; // COD_CONCEPTO NUMBER(10,0)
    private Long codGRPServicio; // COD_GRPSERVICIO NUMBER(10,0)
    private Long codImpuesto; // COD_IMPUESTO NUMBER(10,0)
    private Long codTipImpuesto; // COD_TIPIMPUESTO NUMBER(10,0)
    private Long codZonaImpositiva; // COD_ZONAIMPOSITIVA NUMBER(10,0)
    private Date fecDesde; // FEC_DESDE DATE
    private Date fecHasta; // FEC_HASTA DATE
    private Double numPRCImpuesto; // NUM_PRCIMPUESTO NUMBER(14,4)
    private Long numUmbralMax; // NUM_UMBRAL_MAX NUMBER(10,0)
    private Long numUmbralMin; // NUM_UMBRAL_MIN NUMBER(10,0)
    private String txtImpuesto; // TXT_IMPUESTO VARCHAR2(100 BYTE)

    private transient Long codServicio; // filtro para obtener el iva de un servicio.

    public ImpuestoBIDTO() {
    }

    public ImpuestoBIDTO(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    public ImpuestoBIDTO setCodCatImpositivaObject(Long codCatImpositiva) {
        this.codCatImpositiva = codCatImpositiva;
        return this;
    }

    public ImpuestoBIDTO setCodZonaImpositivaObject(Long zona) {
        this.codZonaImpositiva = zona;
        return this;
    }

    /**
     * @return the codCatImpositiva
     */
    public Long getCodCatImpositiva() {
        return codCatImpositiva;
    }

    /**
     * @param codCatImpositiva
     *            the codCatImpositiva to set
     */
    public void setCodCatImpositiva(Long codCatImpositiva) {
        this.codCatImpositiva = codCatImpositiva;
    }

    /**
     * @return the codConcepto
     */
    public Long getCodConcepto() {
        return codConcepto;
    }

    /**
     * @param codConcepto
     *            the codConcepto to set
     */
    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    /**
     * @return the codGRPServicio
     */
    public Long getCodGRPServicio() {
        return codGRPServicio;
    }

    /**
     * @param codGRPServicio
     *            the codGRPServicio to set
     */
    public void setCodGRPServicio(Long codGRPServicio) {
        this.codGRPServicio = codGRPServicio;
    }

    /**
     * @return the codImpuesto
     */
    public Long getCodImpuesto() {
        return codImpuesto;
    }

    /**
     * @param codImpuesto
     *            the codImpuesto to set
     */
    public void setCodImpuesto(Long codImpuesto) {
        this.codImpuesto = codImpuesto;
    }

    /**
     * @return the codTipImpuesto
     */
    public Long getCodTipImpuesto() {
        return codTipImpuesto;
    }

    /**
     * @param codTipImpuesto
     *            the codTipImpuesto to set
     */
    public void setCodTipImpuesto(Long codTipImpuesto) {
        this.codTipImpuesto = codTipImpuesto;
    }

    /**
     * @return the codZonaImpositiva
     */
    public Long getCodZonaImpositiva() {
        return codZonaImpositiva;
    }

    /**
     * @param codZonaImpositiva
     *            the codZonaImpositiva to set
     */
    public void setCodZonaImpositiva(Long codZonaImpositiva) {
        this.codZonaImpositiva = codZonaImpositiva;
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
     * @return the numPRCImpuesto
     */
    public Double getNumPRCImpuesto() {
        return numPRCImpuesto;
    }

    /**
     * @param numPRCImpuesto
     *            the numPRCImpuesto to set
     */
    public void setNumPRCImpuesto(Double numPRCImpuesto) {
        this.numPRCImpuesto = numPRCImpuesto;
    }

    /**
     * @return the numUmbralMax
     */
    public Long getNumUmbralMax() {
        return numUmbralMax;
    }

    /**
     * @param numUmbralMax
     *            the numUmbralMax to set
     */
    public void setNumUmbralMax(Long numUmbralMax) {
        this.numUmbralMax = numUmbralMax;
    }

    /**
     * @return the numUmbralMin
     */
    public Long getNumUmbralMin() {
        return numUmbralMin;
    }

    /**
     * @param numUmbralMin
     *            the numUmbralMin to set
     */
    public void setNumUmbralMin(Long numUmbralMin) {
        this.numUmbralMin = numUmbralMin;
    }

    /**
     * @return the txtImpuesto
     */
    public String getTxtImpuesto() {
        return txtImpuesto;
    }

    /**
     * @param txtImpuesto
     *            the txtImpuesto to set
     */
    public void setTxtImpuesto(String txtImpuesto) {
        this.txtImpuesto = txtImpuesto;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public ImpuestoBIDTO setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
        return this;
    }

}
