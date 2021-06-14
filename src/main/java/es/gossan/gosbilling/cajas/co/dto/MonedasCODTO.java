package es.gossan.gosbilling.cajas.co.dto;

import es.gossan.core.dto.BasicDTO;

public class MonedasCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3741335085517825060L;

    // id --> COD_MONEDA NUMBER(10,0)
    // name --> TXT_DESCRIPCION VARCHAR2(50 BYTE)

    private Double impMoneda; // IMP_MONEDA NUMBER(15,5)

    public MonedasCODTO() {
    }

    /**
     * @return the impMoneda
     */
    public Double getImpMoneda() {
        return impMoneda;
    }

    /**
     * @param impMoneda
     *            the impMoneda to set
     */
    public void setImpMoneda(Double impMoneda) {
        this.impMoneda = impMoneda;
    }

}