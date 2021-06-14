package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.bean.TiposCicloEnum;

public class CiclosBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5015329361221073375L;

    /**
     * COD_CICLO --> id
     * 
     * DES_CICLO --> string
     */
    private String periodicidad;

    // SE=semanal, QI=quincenal, ME=mensual, BI=bimestral, TR=trimestral, SM=semestral, AN=anual

    public CiclosBIDTO() {
    }

    public CiclosBIDTO(Long id) {
        setId(id);
    }

    public String getTxtPeriocidad() {
        TiposCicloEnum tce = TiposCicloEnum.inverse(periodicidad);
        return tce != null ? tce.getLabel() : "";
    }

    /**
     * @return the periodicidad
     */
    public String getPeriodicidad() {
        return periodicidad;
    }

    /**
     * @param periodicidad
     *            the periodicidad to set
     */
    public void setPeriodicidad(String periodicidad) {
        this.periodicidad = periodicidad;
    }

}
