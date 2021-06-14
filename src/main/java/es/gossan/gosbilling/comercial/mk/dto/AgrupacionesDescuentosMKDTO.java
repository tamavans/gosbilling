package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class AgrupacionesDescuentosMKDTO extends BasicDTO {

    private static final long serialVersionUID = 6763126215756815429L;

    /**
     * COD_AGRUPACION --> id
     * 
     * COD_CUADRANTE COD_SEC FEC_DESDE FEC_HASTA NUM_CICLOS_DESC NUM_CICLOS_APLICAR
     * 
     */

    private AgrupacionesMKDTO agrupacion; // COD_AGRUPACION NUMBER(10,0) Codigo de la agrupacion
    private CuadrantesDescuentoMKDTO cuadrante; // COD_CUADRANTE NUMBER(10,0) Codigo del cuadrante
    private Long codSec; // Codigo secuencial para llevar el control del historico
    private Date fecDesde; // Fecha de inicio de la vigencia del descuento
    private Date fecHasta; // Nulable, Fecha de fin de la vigencia del descuento
    private Long numCiclosAplicar; // nulable, Numero de ciclos que se va a aplicar el descuento, si es nulo se aplica siempre
    private Long numCiclosDesc; // Cada este numero de ciclos se aplicara este descuento, siendo 1 el valor por defecto para indicar que descontamos
                                // todos los ciclos

    // Variables de control gui simplificacion datos facturación descuento numCiclosXXXXXXX
    private Boolean tiempoAplicacion;
    private Boolean cuandoAplica;

    private transient List<Long> cuadranteSelected; // variable utilizada para realizar la baja

    public AgrupacionesDescuentosMKDTO() {
        tiempoAplicacion = true;
        cuandoAplica = true;
    }

    /**
     * @return the agrupacion
     */
    public AgrupacionesMKDTO getAgrupacion() {
        return agrupacion;
    }

    /**
     * @param agrupacion
     *            the agrupacion to set
     */
    public void setAgrupacion(AgrupacionesMKDTO agrupacion) {
        this.agrupacion = agrupacion;
    }

    /**
     * @return the cuadrante
     */
    public CuadrantesDescuentoMKDTO getCuadrante() {
        return cuadrante;
    }

    /**
     * @param cuadrante
     *            the cuadrante to set
     */
    public void setCuadrante(CuadrantesDescuentoMKDTO cuadrante) {
        this.cuadrante = cuadrante;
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
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the numCiclosAplicar
     */
    public Long getNumCiclosAplicar() {
        return numCiclosAplicar;
    }

    /**
     * @param numCiclosAplicar
     *            the numCiclosAplicar to set
     */
    public void setNumCiclosAplicar(Long numCiclosAplicar) {
        this.numCiclosAplicar = numCiclosAplicar;
        tiempoAplicacion = numCiclosAplicar == null || numCiclosAplicar.longValue() == 0;
    }

    /**
     * @return the numCiclosDesc
     */
    public Long getNumCiclosDesc() {
        return numCiclosDesc;
    }

    /**
     * @param numCiclosDesc
     *            the numCiclosDesc to set
     */
    public void setNumCiclosDesc(Long numCiclosDesc) {
        this.numCiclosDesc = numCiclosDesc;
        cuandoAplica = numCiclosDesc != null && numCiclosDesc.longValue() == 1l;
    }

    /**
     * @return the tiempoAplicacion
     */
    public Boolean getTiempoAplicacion() {
        return tiempoAplicacion;
    }

    /**
     * @param tiempoAplicacion
     *            the tiempoAplicacion to set
     */
    public void setTiempoAplicacion(Boolean tiempoAplicacion) {
        this.tiempoAplicacion = tiempoAplicacion;
    }

    /**
     * @return the cuandoAplica
     */
    public Boolean getCuandoAplica() {
        return cuandoAplica;
    }

    /**
     * @param cuandoAplica
     *            the cuandoAplica to set
     */
    public void setCuandoAplica(Boolean cuandoAplica) {
        this.cuandoAplica = cuandoAplica;
    }

    /**
     * @return the cuadranteSelected
     */
    public List<Long> getCuadranteSelected() {
        return cuadranteSelected;
    }

    /**
     * @param cuadranteSelected
     *            the cuadranteSelected to set
     */
    public void setCuadranteSelected(List<Long> cuadranteSelected) {
        this.cuadranteSelected = cuadranteSelected;
    }

}
