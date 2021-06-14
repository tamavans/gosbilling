package es.gossan.gosbilling.callcenter.cl.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class BlackListCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8494297797341909307L;

    private String txtNombre;
    private String txtApellidos;
    private String txtIdentificadorFiscal;
    private String txtTelefono;
    private String txtMail;
    private Date fecEntrada;
    private Date fecSalida;
    private Long codClienteGossan;
    private String txtTelefono2; // para filtrar por un seugndo telefono

    private Boolean filtrarFechaHastaActual;

    public BlackListCLDTO() {
    }

    public BlackListCLDTO(Long id) {
        super.setId(id);
    }

    public BlackListCLDTO(String txtNombre, String txtApellido, Date fecEntrada) {
        this.txtNombre = txtApellido;
        this.txtApellidos = txtApellido;
        this.fecEntrada = fecEntrada;
    }

    public BlackListCLDTO(String txtIdentificadorFiscal) {
        this.txtIdentificadorFiscal = txtIdentificadorFiscal;
    }

    /**
     * @param txtIdentificadorFiscal
     *            the txtIdentificadorFiscal to set
     */
    public final BlackListCLDTO setTxtIdentificadorFiscalObject(String txtIdentificadorFiscal) {
        this.txtIdentificadorFiscal = txtIdentificadorFiscal;
        return this;
    }

    /**
     * @param filtrarFechaHastaActual
     *            the filtrarFechaHastaActual to set
     */
    public final BlackListCLDTO setFiltrarFechaHastaActual(Boolean filtrarFechaHastaActual) {
        this.filtrarFechaHastaActual = filtrarFechaHastaActual;
        return this;
    }

    /**
     * @return the filtrarFechaHastaActual
     */
    public final Boolean getFiltrarFechaHastaActual() {
        return filtrarFechaHastaActual;
    }

    /**
     * @return the txtNombre
     */
    public final String getTxtNombre() {
        return txtNombre;
    }

    /**
     * @param txtNombre
     *            the txtNombre to set
     */
    public final void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the txtApellidos
     */
    public final String getTxtApellidos() {
        return txtApellidos;
    }

    /**
     * @param txtApellidos
     *            the txtApellidos to set
     */
    public final void setTxtApellidos(String txtApellidos) {
        this.txtApellidos = txtApellidos;
    }

    /**
     * @return the txtIdentificadorFiscal
     */
    public final String getTxtIdentificadorFiscal() {
        return txtIdentificadorFiscal;
    }

    /**
     * @param txtIdentificadorFiscal
     *            the txtIdentificadorFiscal to set
     */
    public final void setTxtIdentificadorFiscal(String txtIdentificadorFiscal) {
        this.txtIdentificadorFiscal = txtIdentificadorFiscal;
    }

    /**
     * @return the txtTelefono
     */
    public final String getTxtTelefono() {
        return txtTelefono;
    }

    /**
     * @param txtTelefono
     *            the txtTelefono to set
     */
    public final void setTxtTelefono(String txtTelefono) {
        this.txtTelefono = txtTelefono;
    }

    /**
     * @return the txtMail
     */
    public final String getTxtMail() {
        return txtMail;
    }

    /**
     * @param txtMail
     *            the txtMail to set
     */
    public final void setTxtMail(String txtMail) {
        this.txtMail = txtMail;
    }

    /**
     * @return the fecEntrada
     */
    public final Date getFecEntrada() {
        return fecEntrada;
    }

    /**
     * @param fecEntrada
     *            the fecEntrada to set
     */
    public final void setFecEntrada(Date fecEntrada) {
        this.fecEntrada = fecEntrada;
    }

    /**
     * @return the fecSalida
     */
    public final Date getFecSalida() {
        return fecSalida;
    }

    /**
     * @param fecSalida
     *            the fecSalida to set
     */
    public final void setFecSalida(Date fecSalida) {
        this.fecSalida = fecSalida;
    }

    /**
     * @return the codClienteGossan
     */
    public final Long getCodClienteGossan() {
        return codClienteGossan;
    }

    /**
     * @param codClienteGossan
     *            the codClienteGossan to set
     */
    public final void setCodClienteGossan(Long codClienteGossan) {
        this.codClienteGossan = codClienteGossan;
    }

    /**
     * @return the txtTelefono2
     */
    public final String getTxtTelefono2() {
        return txtTelefono2;
    }

    /**
     * @param txtTelefono2
     *            the txtTelefono2 to set
     */
    public final void setTxtTelefono2(String txtTelefono2) {
        this.txtTelefono2 = txtTelefono2;
    }

}