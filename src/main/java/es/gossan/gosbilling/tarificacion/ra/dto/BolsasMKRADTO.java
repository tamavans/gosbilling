package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class BolsasMKRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4927056208420182389L;

    // id --> COD_BOLSA NUMBER(10,0)
    // name --> TXT_NAME
    private Double impConsumoMinimo;
    private Long numMinutos;

    public BolsasMKRADTO() {
    }

    /**
     * @return the impConsumoMinimo
     */
    public Double getImpConsumoMinimo() {
        return impConsumoMinimo;
    }

    /**
     * @param impConsumoMinimo
     *            the impConsumoMinimo to set
     */
    public void setImpConsumoMinimo(Double impConsumoMinimo) {
        this.impConsumoMinimo = impConsumoMinimo;
    }

    /**
     * @return the numMinutos
     */
    public Long getNumMinutos() {
        return numMinutos;
    }

    /**
     * @param numMinutos
     *            the numMinutos to set
     */
    public void setNumMinutos(Long numMinutos) {
        this.numMinutos = numMinutos;
    }

}