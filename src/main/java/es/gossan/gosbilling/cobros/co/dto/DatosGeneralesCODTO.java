package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class DatosGeneralesCODTO extends BasicDTO {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -1326756315084800082L;

    private Long codOficinaN19;
    private Date fecRecursividad;
    private Long impUmbralMinimoCancelado;
    private Long indACobradorDevolucion;
    private Long indAnularPagosSup;
    private Long indCreacionN19Varios;
    private String indFiscal;
    private Long indPagoManualCobrado;
    private Long indRemesarDevN19;
    private String indSufijoEnvio;
    private Long numDiasGeneracionBanco;
    private String txtPresentador;

    public DatosGeneralesCODTO() {
    }

    /**
     * @return the codOficinaN19
     */
    public final Long getCodOficinaN19() {
        return codOficinaN19;
    }

    /**
     * @param codOficinaN19
     *            the codOficinaN19 to set
     */
    public final void setCodOficinaN19(Long codOficinaN19) {
        this.codOficinaN19 = codOficinaN19;
    }

    /**
     * @return the fecRecursividad
     */
    public final Date getFecRecursividad() {
        return fecRecursividad;
    }

    /**
     * @param fecRecursividad
     *            the fecRecursividad to set
     */
    public final void setFecRecursividad(Date fecRecursividad) {
        this.fecRecursividad = fecRecursividad;
    }

    /**
     * @return the impUmbralMinimoCancelado
     */
    public final Long getImpUmbralMinimoCancelado() {
        return impUmbralMinimoCancelado;
    }

    /**
     * @param impUmbralMinimoCancelado
     *            the impUmbralMinimoCancelado to set
     */
    public final void setImpUmbralMinimoCancelado(Long impUmbralMinimoCancelado) {
        this.impUmbralMinimoCancelado = impUmbralMinimoCancelado;
    }

    /**
     * @return the indACobradorDevolucion
     */
    public final Long getIndACobradorDevolucion() {
        return indACobradorDevolucion;
    }

    /**
     * @param indACobradorDevolucion
     *            the indACobradorDevolucion to set
     */
    public final void setIndACobradorDevolucion(Long indACobradorDevolucion) {
        this.indACobradorDevolucion = indACobradorDevolucion;
    }

    /**
     * @return the indAnularPagosSup
     */
    public final Long getIndAnularPagosSup() {
        return indAnularPagosSup;
    }

    /**
     * @param indAnularPagosSup
     *            the indAnularPagosSup to set
     */
    public final void setIndAnularPagosSup(Long indAnularPagosSup) {
        this.indAnularPagosSup = indAnularPagosSup;
    }

    /**
     * @return the indCreacionN19Varios
     */
    public final Long getIndCreacionN19Varios() {
        return indCreacionN19Varios;
    }

    /**
     * @param indCreacionN19Varios
     *            the indCreacionN19Varios to set
     */
    public final void setIndCreacionN19Varios(Long indCreacionN19Varios) {
        this.indCreacionN19Varios = indCreacionN19Varios;
    }

    /**
     * @return the indFiscal
     */
    public final String getIndFiscal() {
        return indFiscal;
    }

    /**
     * @param indFiscal
     *            the indFiscal to set
     */
    public final void setIndFiscal(String indFiscal) {
        this.indFiscal = indFiscal;
    }

    /**
     * @return the indPagoManualCobrado
     */
    public final Long getIndPagoManualCobrado() {
        return indPagoManualCobrado;
    }

    /**
     * @param indPagoManualCobrado
     *            the indPagoManualCobrado to set
     */
    public final void setIndPagoManualCobrado(Long indPagoManualCobrado) {
        this.indPagoManualCobrado = indPagoManualCobrado;
    }

    /**
     * @return the indRemesarDevN19
     */
    public final Long getIndRemesarDevN19() {
        return indRemesarDevN19;
    }

    /**
     * @param indRemesarDevN19
     *            the indRemesarDevN19 to set
     */
    public final void setIndRemesarDevN19(Long indRemesarDevN19) {
        this.indRemesarDevN19 = indRemesarDevN19;
    }

    /**
     * @return the indSufijoEnvio
     */
    public final String getIndSufijoEnvio() {
        return indSufijoEnvio;
    }

    /**
     * @param indSufijoEnvio
     *            the indSufijoEnvio to set
     */
    public final void setIndSufijoEnvio(String indSufijoEnvio) {
        this.indSufijoEnvio = indSufijoEnvio;
    }

    /**
     * @return the numDiasGeneracionBanco
     */
    public final Long getNumDiasGeneracionBanco() {
        return numDiasGeneracionBanco;
    }

    /**
     * @param numDiasGeneracionBanco
     *            the numDiasGeneracionBanco to set
     */
    public final void setNumDiasGeneracionBanco(Long numDiasGeneracionBanco) {
        this.numDiasGeneracionBanco = numDiasGeneracionBanco;
    }

    /**
     * @return the txtPresentador
     */
    public final String getTxtPresentador() {
        return txtPresentador;
    }

    /**
     * @param txtPresentador
     *            the txtPresentador to set
     */
    public final void setTxtPresentador(String txtPresentador) {
        this.txtPresentador = txtPresentador;
    }

}
