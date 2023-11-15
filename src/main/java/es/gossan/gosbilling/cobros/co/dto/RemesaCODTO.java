package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class RemesaCODTO extends BasicDTO {

    private static final long serialVersionUID = -5543742921727658786L;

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

    public final String getFecEnRemesa() {
        return fecEnRemesa;
    }

    public final void setFecEnRemesa(String fecEnRemesa) {
        this.fecEnRemesa = fecEnRemesa;
    }

    public final Date getFecRemesa() {
        return fecRemesa;
    }

    public final void setFecRemesa(Date fecRemesa) {
        this.fecRemesa = fecRemesa;
    }

    public final Integer getIndPaContable() {
        return indPaContable;
    }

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