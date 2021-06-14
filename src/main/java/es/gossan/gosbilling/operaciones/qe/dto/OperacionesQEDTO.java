package es.gossan.gosbilling.operaciones.qe.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

@Deprecated
public class OperacionesQEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6470280795331926568L;

    private Long codCodigo;
    private Long codOperacion;
    private Long codProvision;
    private Long codSec;
    private Long codSecundario;
    private Long codTabla;
    private Date fecOperacion;
    private String txtMensaje;

    public OperacionesQEDTO() {
    }

    /**
     * @return the codCodigo
     */
    public Long getCodCodigo() {
        return codCodigo;
    }

    /**
     * @param codCodigo
     *            the codCodigo to set
     */
    public void setCodCodigo(Long codCodigo) {
        this.codCodigo = codCodigo;
    }

    /**
     * @return the codOperacion
     */
    public Long getCodOperacion() {
        return codOperacion;
    }

    /**
     * @param codOperacion
     *            the codOperacion to set
     */
    public void setCodOperacion(Long codOperacion) {
        this.codOperacion = codOperacion;
    }

    /**
     * @return the codProvision
     */
    public Long getCodProvision() {
        return codProvision;
    }

    /**
     * @param codProvision
     *            the codProvision to set
     */
    public void setCodProvision(Long codProvision) {
        this.codProvision = codProvision;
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
     * @return the codSecundario
     */
    public Long getCodSecundario() {
        return codSecundario;
    }

    /**
     * @param codSecundario
     *            the codSecundario to set
     */
    public void setCodSecundario(Long codSecundario) {
        this.codSecundario = codSecundario;
    }

    /**
     * @return the codTabla
     */
    public Long getCodTabla() {
        return codTabla;
    }

    /**
     * @param codTabla
     *            the codTabla to set
     */
    public void setCodTabla(Long codTabla) {
        this.codTabla = codTabla;
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @return the txtMensaje
     */
    public String getTxtMensaje() {
        return txtMensaje;
    }

    /**
     * @param txtMensaje
     *            the txtMensaje to set
     */
    public void setTxtMensaje(String txtMensaje) {
        this.txtMensaje = txtMensaje;
    }

}