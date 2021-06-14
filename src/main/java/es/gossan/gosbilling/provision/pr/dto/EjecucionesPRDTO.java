package es.gossan.gosbilling.provision.pr.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class EjecucionesPRDTO extends BasicDTO {

    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = 7152529702031790744L;

    private Long codAbonado; // COD_ABONADO NUMBER(10,0)
    // id --> COD_EJECUCION NUMBER(10,0)
    private Long codServicio; // COD_SERVICIO NUMBER(10,0)
    private Date fecEjecucion; // FEC_EJECUCION DATE
    private String resultado; // LOB_RESULTADO CLOB
    private String txtComando; // TXT_COMANDO VARCHAR2(1000 BYTE)

    public EjecucionesPRDTO() {
    }

    public EjecucionesPRDTO setIdObject(Long id) {
        setId(id);
        return this;
    }

    /**
     * @return the codServicio
     */
    public final Long getCodServicio() {
        return codServicio;
    }

    /**
     * @param codServicio
     *            the codServicio to set
     */
    public final void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    /**
     * @return the fecEjecucion
     */
    public final Date getFecEjecucion() {
        return fecEjecucion;
    }

    /**
     * @param fecEjecucion
     *            the fecEjecucion to set
     */
    public final void setFecEjecucion(Date fecEjecucion) {
        this.fecEjecucion = fecEjecucion;
    }

    /**
     * @return the resultado
     */
    public final String getResultado() {
        return resultado;
    }

    /**
     * @param resultado
     *            the resultado to set
     */
    public final void setResultado(String resultado) {
        this.resultado = resultado;
    }

    /**
     * @return the txtComando
     */
    public final String getTxtComando() {
        return txtComando;
    }

    /**
     * @param txtComando
     *            the txtComando to set
     */
    public final void setTxtComando(String txtComando) {
        this.txtComando = txtComando;
    }

    /**
     * @return the codAbonado
     */
    public final Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public final void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

}