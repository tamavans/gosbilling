package es.gossan.gosbilling.facturas.bi.dto;

import es.gossan.core.dto.BasicDTO;

public class DatosGeneralesBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1815814920035867501L;

    private Long boolDescuentosAcumAbonado; // Indica si al calcular los descuentos acumula por abonado o a la factura
    private Long boolSecCodCliente; // Indica si se accede al secuencial de cliente con nextval o currval
    private Long conceptoIndAdelantado; // Valor por defecto para la forma de pago de un concepto por empresa, 1 - adelantado, 0 - vencido
    private Long indCobromanualAuto; // Si realizamos el pago manual automaticamente
    private Long indPasoacobrosAuto; // Paso a cobros automatico
    private Long indRehabilitacionAlta; //
    private Long numDiasCarenciaRegAbonado; // Numero de dias de carencia en abonados para aplicar cambio PAQ
    private Long numDiasVencimientoStartup; // Numero de dias para el vencimiento de las facturas de startup
    private Long numMonedaPrecision; // La precision de la moneda
    private Long numSegCarenFechaEmision; // Numero de segundo para calcular la fecha de emision desde fecha hasta de periodo
    private Long numSegundosMinimos; // Numero de Segundos minimos para facturar

    public DatosGeneralesBIDTO() {
    }

    /**
     * @return the boolDescuentosAcumAbonado
     */
    public Long getBoolDescuentosAcumAbonado() {
        return boolDescuentosAcumAbonado;
    }

    /**
     * @param boolDescuentosAcumAbonado
     *            the boolDescuentosAcumAbonado to set
     */
    public void setBoolDescuentosAcumAbonado(Long boolDescuentosAcumAbonado) {
        this.boolDescuentosAcumAbonado = boolDescuentosAcumAbonado;
    }

    /**
     * @return the boolSecCodCliente
     */
    public Long getBoolSecCodCliente() {
        return boolSecCodCliente;
    }

    /**
     * @param boolSecCodCliente
     *            the boolSecCodCliente to set
     */
    public void setBoolSecCodCliente(Long boolSecCodCliente) {
        this.boolSecCodCliente = boolSecCodCliente;
    }

    /**
     * @return the conceptoIndAdelantado
     */
    public Long getConceptoIndAdelantado() {
        return conceptoIndAdelantado;
    }

    /**
     * @param conceptoIndAdelantado
     *            the conceptoIndAdelantado to set
     */
    public void setConceptoIndAdelantado(Long conceptoIndAdelantado) {
        this.conceptoIndAdelantado = conceptoIndAdelantado;
    }

    /**
     * @return the indCobromanualAuto
     */
    public Long getIndCobromanualAuto() {
        return indCobromanualAuto;
    }

    /**
     * @param indCobromanualAuto
     *            the indCobromanualAuto to set
     */
    public void setIndCobromanualAuto(Long indCobromanualAuto) {
        this.indCobromanualAuto = indCobromanualAuto;
    }

    /**
     * @return the indPasoacobrosAuto
     */
    public Long getIndPasoacobrosAuto() {
        return indPasoacobrosAuto;
    }

    /**
     * @param indPasoacobrosAuto
     *            the indPasoacobrosAuto to set
     */
    public void setIndPasoacobrosAuto(Long indPasoacobrosAuto) {
        this.indPasoacobrosAuto = indPasoacobrosAuto;
    }

    /**
     * @return the indRehabilitacionAlta
     */
    public Long getIndRehabilitacionAlta() {
        return indRehabilitacionAlta;
    }

    /**
     * @param indRehabilitacionAlta
     *            the indRehabilitacionAlta to set
     */
    public void setIndRehabilitacionAlta(Long indRehabilitacionAlta) {
        this.indRehabilitacionAlta = indRehabilitacionAlta;
    }

    /**
     * @return the numDiasCarenciaRegAbonado
     */
    public Long getNumDiasCarenciaRegAbonado() {
        return numDiasCarenciaRegAbonado;
    }

    /**
     * @param numDiasCarenciaRegAbonado
     *            the numDiasCarenciaRegAbonado to set
     */
    public void setNumDiasCarenciaRegAbonado(Long numDiasCarenciaRegAbonado) {
        this.numDiasCarenciaRegAbonado = numDiasCarenciaRegAbonado;
    }

    /**
     * @return the numDiasVencimientoStartup
     */
    public Long getNumDiasVencimientoStartup() {
        return numDiasVencimientoStartup;
    }

    /**
     * @param numDiasVencimientoStartup
     *            the numDiasVencimientoStartup to set
     */
    public void setNumDiasVencimientoStartup(Long numDiasVencimientoStartup) {
        this.numDiasVencimientoStartup = numDiasVencimientoStartup;
    }

    /**
     * @return the numMonedaPrecision
     */
    public Long getNumMonedaPrecision() {
        return numMonedaPrecision;
    }

    /**
     * @param numMonedaPrecision
     *            the numMonedaPrecision to set
     */
    public void setNumMonedaPrecision(Long numMonedaPrecision) {
        this.numMonedaPrecision = numMonedaPrecision;
    }

    /**
     * @return the numSegCarenFechaEmision
     */
    public Long getNumSegCarenFechaEmision() {
        return numSegCarenFechaEmision;
    }

    /**
     * @param numSegCarenFechaEmision
     *            the numSegCarenFechaEmision to set
     */
    public void setNumSegCarenFechaEmision(Long numSegCarenFechaEmision) {
        this.numSegCarenFechaEmision = numSegCarenFechaEmision;
    }

    /**
     * @return the numSegundosMinimos
     */
    public Long getNumSegundosMinimos() {
        return numSegundosMinimos;
    }

    /**
     * @param numSegundosMinimos
     *            the numSegundosMinimos to set
     */
    public void setNumSegundosMinimos(Long numSegundosMinimos) {
        this.numSegundosMinimos = numSegundosMinimos;
    }

}