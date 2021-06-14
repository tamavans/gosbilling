package es.gossan.gosbilling.cajas.co.dto;

import es.gossan.core.dto.BasicDTO;

public class ArqueosCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6156842156581973164L;

    private CabecerasCajaCODTO cabecera; // pk' --> COD_CABECERA_CAJA
    private MonedasCODTO moneda; // pk'' --> COD_MONEDA
    private Long numCantidad; // NUM_CANTIDAD

    public ArqueosCODTO() {
    }

    /**
     * @return the cabecera
     */
    public CabecerasCajaCODTO getCabecera() {
        return cabecera;
    }

    /**
     * @param cabecera
     *            the cabecera to set
     */
    public void setCabecera(CabecerasCajaCODTO cabecera) {
        this.cabecera = cabecera;
    }

    /**
     * @return the moneda
     */
    public MonedasCODTO getMoneda() {
        return moneda;
    }

    /**
     * @param moneda
     *            the moneda to set
     */
    public void setMoneda(MonedasCODTO moneda) {
        this.moneda = moneda;
    }

    /**
     * @return the numCantidad
     */
    public Long getNumCantidad() {
        return numCantidad;
    }

    /**
     * @param numCantidad
     *            the numCantidad to set
     */
    public void setNumCantidad(Long numCantidad) {
        this.numCantidad = numCantidad;
    }

}