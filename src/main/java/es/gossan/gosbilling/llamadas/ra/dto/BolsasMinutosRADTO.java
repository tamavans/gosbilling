package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class BolsasMinutosRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -6559383026305268845L;

    // private Long codBolsa; --> super.id
    private Long codCliente;
    private Long codAbonado;
    private Long codPeriodo;
    // private PeriodosBIDTO periodo;
    private Integer indTipo;

    private Long numMinutoslibresInicial;
    private Long numMinutoslibersActual;
    private Double impConsumominimoActual;
    private Double impConsumominimoInicial;

    private Boolean bolsaDeCliente = null;

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the numMinutoslibresInicial
     */
    public Long getNumMinutoslibresInicial() {
        return numMinutoslibresInicial;
    }

    /**
     * @param numMinutoslibresInicial
     *            the numMinutoslibresInicial to set
     */
    public void setNumMinutoslibresInicial(Long numMinutoslibresInicial) {
        this.numMinutoslibresInicial = numMinutoslibresInicial;
    }

    /**
     * @return the numMinutoslibersActual
     */
    public Long getNumMinutoslibersActual() {
        return numMinutoslibersActual;
    }

    /**
     * @param numMinutoslibersActual
     *            the numMinutoslibersActual to set
     */
    public void setNumMinutoslibersActual(Long numMinutoslibersActual) {
        this.numMinutoslibersActual = numMinutoslibersActual;
    }

    /**
     * @return the impConsumominimoActual
     */
    public Double getImpConsumominimoActual() {
        return impConsumominimoActual;
    }

    /**
     * @param impConsumominimoActual
     *            the impConsumominimoActual to set
     */
    public void setImpConsumominimoActual(Double impConsumominimoActual) {
        this.impConsumominimoActual = impConsumominimoActual;
    }

    /**
     * @return the impConsumominimoInicial
     */
    public Double getImpConsumominimoInicial() {
        return impConsumominimoInicial;
    }

    /**
     * @param impConsumominimoInicial
     *            the impConsumominimoInicial to set
     */
    public void setImpConsumominimoInicial(Double impConsumominimoInicial) {
        this.impConsumominimoInicial = impConsumominimoInicial;
    }

    public Boolean getBolsaDeCliente() {
        return bolsaDeCliente;
    }

    public void setBolsaDeCliente(Boolean bolsaDeCliente) {
        this.bolsaDeCliente = bolsaDeCliente;
    }

    public Integer getIndTipo() {
        return indTipo;
    }

    public void setIndTipo(Integer indTipo) {
        this.indTipo = indTipo;
    }

}