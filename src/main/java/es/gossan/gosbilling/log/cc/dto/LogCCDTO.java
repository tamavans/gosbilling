package es.gossan.gosbilling.log.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class LogCCDTO extends BasicDTO {

    /**
     * serail uid.
     */
    private static final long serialVersionUID = -4127264834630417892L;

    /**
     * usuario
     */
    private String txtUsuario;
    /**
     * operacion
     */
    private String txtOperacion;
    /**
     * fecha de la operación
     */
    private Date fecOperacion;
    /**
     * codigo cliente
     */
    private String codCliente;
    /**
     * codAbonado
     */
    private String codAbonado;

    private String txtDetalle;

    private Class<?> clase;

    /**
     * xdefect
     */
    public LogCCDTO() {
    }

    /**
     * @return the txtUsuario
     */
    public String getTxtUsuario() {
        return txtUsuario;
    }

    /**
     * @param txtUsuario
     *            the txtUsuario to set
     */
    public void setTxtUsuario(String txtUsuario) {
        this.txtUsuario = txtUsuario;
    }

    /**
     * @return the txtOperacion
     */
    public String getTxtOperacion() {
        return txtOperacion;
    }

    /**
     * @param txtOperacion
     *            the txtOperacion to set
     */
    public void setTxtOperacion(String txtOperacion) {
        this.txtOperacion = txtOperacion;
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
     * @return the codCliente
     */
    public String getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codAbonado
     */
    public String getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(String codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the clase
     */
    public Class<?> getClase() {
        return clase;
    }

    /**
     * @param clase
     *            the clase to set
     */
    public void setClase(Class<?> clase) {
        this.clase = clase;
    }

    /**
     * @return the txtDetalle
     */
    public String getTxtDetalle() {
        return txtDetalle;
    }

    /**
     * @param txtDetalle
     *            the txtDetalle to set
     */
    public void setTxtDetalle(String txtDetalle) {
        this.txtDetalle = txtDetalle;
    }

}
