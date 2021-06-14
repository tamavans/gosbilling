package es.gossan.gosbilling.param.re.reporting.dto;

import java.util.Date;

public class LogReportDTO {

    private String txtNombre;
    private Date fecEjecucion;
    private String numIni;
    private String numFin;
    private int error;
    private String txtUser;
    private int tipo;

    public LogReportDTO() {
    }

    /**
     * @return the txtNombre
     */
    public String getTxtNombre() {
        return txtNombre;
    }

    /**
     * @param txtNombre
     *            the txtNombre to set
     */
    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the fecEjecucion
     */
    public Date getFecEjecucion() {
        return fecEjecucion;
    }

    /**
     * @param fecEjecucion
     *            the fecEjecucion to set
     */
    public void setFecEjecucion(Date fecEjecucion) {
        this.fecEjecucion = fecEjecucion;
    }

    /**
     * @return the numIni
     */
    public String getNumIni() {
        return numIni;
    }

    /**
     * @param numIni
     *            the numIni to set
     */
    public void setNumIni(String numIni) {
        this.numIni = numIni;
    }

    /**
     * @return the numFin
     */
    public String getNumFin() {
        return numFin;
    }

    /**
     * @param numFin
     *            the numFin to set
     */
    public void setNumFin(String numFin) {
        this.numFin = numFin;
    }

    /**
     * @return the error
     */
    public int getError() {
        return error;
    }

    /**
     * @param error
     *            the error to set
     */
    public void setError(int error) {
        this.error = error;
    }

    public String getTxtUser() {
        return txtUser;
    }

    public void setTxtUser(String txtUser) {
        this.txtUser = txtUser;
    }

    public int getTipo() {
        return tipo;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
    }

}
