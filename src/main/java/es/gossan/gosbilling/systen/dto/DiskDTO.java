package es.gossan.gosbilling.systen.dto;

import java.io.Serializable;

public class DiskDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2413260955062375812L;

    private int satus; // 0 OK, 1 aviso, 2, al limite, 3 lleno
    private String name;
    private String total;
    private String ocupado;
    private String libre;
    private String porcentaje; // ocupado

    public DiskDTO() {
    }

    public DiskDTO(String name, String total, String ocupado, String libre) {
        this.name = name;
        this.total = total;
        this.ocupado = ocupado;
        this.libre = libre;
    }

    public int getSatus() {
        return satus;
    }

    public void setSatus(int satus) {
        this.satus = satus;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getOcupado() {
        return ocupado;
    }

    public void setOcupado(String ocupado) {
        this.ocupado = ocupado;
    }

    public String getLibre() {
        return libre;
    }

    public void setLibre(String libre) {
        this.libre = libre;
    }

    public String getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(String porcentaje) {
        this.porcentaje = porcentaje;
    }

}
