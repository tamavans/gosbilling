package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public class IVCTOAbonadoCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3376101795963372110L;

    private IVCTOCCDTO cto;
    private Integer puerto;
    private Integer estado;
    private AbonadosCCDTO abonado;
    private Date fecIntro;

    public IVCTOAbonadoCCDTO() {
    }

    public IVCTOAbonadoCCDTO add(AbonadosCCDTO abon) {
        this.abonado = abon;
        return this;
    }

    public IVCTOAbonadoCCDTO add(IVCTOCCDTO cto) {
        this.cto = cto;
        return this;
    }

    public IVCTOAbonadoCCDTO(IVCTOCCDTO cto) {
        this.cto = cto;
    }

    public IVCTOCCDTO getCto() {
        return cto;
    }

    public void setCto(IVCTOCCDTO cto) {
        this.cto = cto;
    }

    public Integer getPuerto() {
        return puerto;
    }

    public void setPuerto(Integer puerto) {
        this.puerto = puerto;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

}