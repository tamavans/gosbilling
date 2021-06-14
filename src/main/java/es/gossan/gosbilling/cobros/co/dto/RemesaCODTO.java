package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class RemesaCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5543742921727658786L;

    // COD_REMESA --> ID
    private String fecEnRemesa;
    private Date fecRemesa;
    private Integer indPaContable;
    private String fileName;
    private Date fecSistema;
    private String usuario;
    private String ficheroRemesa;

    public Date getFecSistema() {
        return fecSistema;
    }

    public void setFecSistema(Date fecSistema) {
        this.fecSistema = fecSistema;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getFicheroRemesa() {
        return ficheroRemesa;
    }

    public void setFicheroRemesa(String ficheroRemesa) {
        this.ficheroRemesa = ficheroRemesa;
    }

    public RemesaCODTO() {
    }

    public RemesaCODTO setIndPaContableObject(Integer indPaContable) {
        setIndPaContable(indPaContable);
        return this;
    }

    /**
     * @return the fecEnRemesa
     */
    public final String getFecEnRemesa() {
        return fecEnRemesa;
    }

    /**
     * @param fecEnRemesa
     *            the fecEnRemesa to set
     */
    public final void setFecEnRemesa(String fecEnRemesa) {
        this.fecEnRemesa = fecEnRemesa;
    }

    /**
     * @return the fecRemesa
     */
    public final Date getFecRemesa() {
        return fecRemesa;
    }

    /**
     * @param fecRemesa
     *            the fecRemesa to set
     */
    public final void setFecRemesa(Date fecRemesa) {
        this.fecRemesa = fecRemesa;
    }

    /**
     * @return the indPaContable
     */
    public final Integer getIndPaContable() {
        return indPaContable;
    }

    /**
     * @param indPaContable
     *            the indPaContable to set
     */
    public final void setIndPaContable(Integer indPaContable) {
        this.indPaContable = indPaContable;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

}