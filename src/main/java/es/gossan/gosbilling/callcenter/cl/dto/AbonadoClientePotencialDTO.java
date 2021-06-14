package es.gossan.gosbilling.callcenter.cl.dto;

import java.util.List;

import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public class AbonadoClientePotencialDTO extends AbonadosCCDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8547386791699069924L;

    private Double impPrecioServicioAlta; // coste total de los servicios de alta contratados
    private List<AbonadoServicioCCDTO> serviciosObligatorios;

    /**
     * @return the impPrecioServicioAlta
     */
    public final Double getImpPrecioServicioAlta() {
        return impPrecioServicioAlta;
    }

    /**
     * @param impPrecioServicioAlta
     *            the impPrecioServicioAlta to set
     */
    public final void setImpPrecioServicioAlta(Double impPrecioServicioAlta) {
        this.impPrecioServicioAlta = impPrecioServicioAlta;
    }

    // interesa comparar por la referencia de memoria
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        else
            return false;
    }

    public final List<AbonadoServicioCCDTO> getServiciosObligatorios() {
        return serviciosObligatorios;
    }

    public final void setServiciosObligatorios(List<AbonadoServicioCCDTO> serviciosObligatorios) {
        this.serviciosObligatorios = serviciosObligatorios;
    }
}
