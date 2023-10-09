package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class PenalizacionAbonadoCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1184864337545587506L;
    public static final int IMP_FIJO = 0;
    public static final int IMP_PRORRATEO = 1;

    private PenalizacionCCDTO penalizacion;
    private Long codAbonado;
    private Date fecIntro;
    private Date fecDesde;
    private Integer indTipo; // aplicacion 0 : importe fijo, 1: prorrateo ;
    private transient PenalizacionAbonadoGenerarCargoEnum generarCargo;

    private transient Boolean eliminar = null;
    private transient Long codCliente = null;

    public PenalizacionAbonadoCCDTO() {
        this(null);
    }

    public PenalizacionAbonadoCCDTO(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public Date getFecIntro() {
        return fecIntro;
    }

    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public PenalizacionAbonadoCCDTO setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    public PenalizacionCCDTO getPenalizacion() {
        return penalizacion;
    }

    public void setPenalizacion(PenalizacionCCDTO penalizacion) {
        this.penalizacion = penalizacion;
    }

    public Boolean getEliminar() {
        return eliminar;
    }

    public void setEliminar(Boolean eliminar) {
        this.eliminar = eliminar;
    }

    public PenalizacionAbonadoGenerarCargoEnum getGenerarCargo() {
        return generarCargo;
    }

    public void setGenerarCargo(PenalizacionAbonadoGenerarCargoEnum generarCargo) {
        this.generarCargo = generarCargo;
    }

}
