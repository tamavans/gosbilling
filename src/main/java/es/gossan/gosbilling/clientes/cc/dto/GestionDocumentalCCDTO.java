package es.gossan.gosbilling.clientes.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class GestionDocumentalCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 1310907985645868398L;

    private byte[] binFichero;
    private Long codCliente;
    private Date fecFichero;
    private String tipo;
    private Long codIncidencia;
    private Integer indEstado;
    private String storeId;
    private Long codAbonado;
    private String externalId;
    private String usuario;

    // private String txtDescripcion; --> super.description
    // private String txtNombre ; --> super.name

    public GestionDocumentalCCDTO() {
    }

    public GestionDocumentalCCDTO(Long id) {
        this();
        this.setId(id);
    }

    public GestionDocumentalCCDTO setCodClienteObject(Long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    public GestionDocumentalCCDTO setNameDoc(String name) {
        setName(name);
        return this;
    }

    public GestionDocumentalCCDTO setCodIncidenciaObject(Long codIncidencias) {
        this.codIncidencia = codIncidencias;
        return this;
    }

    public GestionDocumentalCCDTO setTipoObject(String tipo) {
        this.tipo = tipo;
        return this;
    }

    /**
     * @return the binFichero
     */
    public byte[] getBinFichero() {
        return binFichero;
    }

    /**
     * @param binFichero
     *            the binFichero to set
     */
    public void setBinFichero(byte[] binFichero) {
        this.binFichero = binFichero;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the fecFichero
     */
    public Date getFecFichero() {
        return fecFichero;
    }

    /**
     * @param fecFichero
     *            the fecFichero to set
     */
    public void setFecFichero(Date fecFichero) {
        this.fecFichero = fecFichero;
    }

    /**
     * @return the tipo
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the codIncidencia
     */
    public final Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public final void setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
    }

    public Integer getIndEstado() {
        return indEstado;
    }

    public void setIndEstado(Integer indEstado) {
        this.indEstado = indEstado;
    }

    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

}