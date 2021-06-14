package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class AcumuladoRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8024131216529791290L;

    private Long codAbonado; // Codigo de abonado
    private Long codPeriodo; // Ciclo de Facturacion
    private Long codOperador; // Codigo del Carrier.
    // private Long codTipllamada;
    private TipLlamadaRADTO tipoLlamada; // Tipo de la llamada
    private String codFrancons; // Franja de Consumo en la que se encuentra el abonado.
    // private Long codFranhorasoc;
    private DesFranHorAsocRADTO frajaHoraria; // Franja Horaria Asociada
    private String tipMinuto;
    private Long numFactinterno; // Numero de Proceso para Facturacion.
    private Long codCliente; // Codigo de cliente
    private Long numLlamadas; // Numero de llamadas
    private Long durLlamadas2; // Numero de llamadas
    private Long numSegundos; // Segundos consumidos
    private Double impLlamada; // Importe de las llamadas
    private Long oldNumFactInterno; // numero de factura interno
    private Long numConexiones;

    public AcumuladoRADTO() {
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
     * @return the codOperador
     */
    public Long getCodOperador() {
        return codOperador;
    }

    /**
     * @param codOperador
     *            the codOperador to set
     */
    public void setCodOperador(Long codOperador) {
        this.codOperador = codOperador;
    }

    /**
     * @return the tipoLlamada
     */
    public TipLlamadaRADTO getTipoLlamada() {
        return tipoLlamada;
    }

    /**
     * @param tipoLlamada
     *            the tipoLlamada to set
     */
    public void setTipoLlamada(TipLlamadaRADTO tipoLlamada) {
        this.tipoLlamada = tipoLlamada;
    }

    /**
     * @return the codFrancons
     */
    public String getCodFrancons() {
        return codFrancons;
    }

    /**
     * @param codFrancons
     *            the codFrancons to set
     */
    public void setCodFrancons(String codFrancons) {
        this.codFrancons = codFrancons;
    }

    /**
     * @return the frajaHoraria
     */
    public DesFranHorAsocRADTO getFrajaHoraria() {
        return frajaHoraria;
    }

    /**
     * @param frajaHoraria
     *            the frajaHoraria to set
     */
    public void setFrajaHoraria(DesFranHorAsocRADTO frajaHoraria) {
        this.frajaHoraria = frajaHoraria;
    }

    /**
     * @return the tipMinuto
     */
    public String getTipMinuto() {
        return tipMinuto;
    }

    /**
     * @param tipMinuto
     *            the tipMinuto to set
     */
    public void setTipMinuto(String tipMinuto) {
        this.tipMinuto = tipMinuto;
    }

    /**
     * @return the numFactinterno
     */
    public Long getNumFactinterno() {
        return numFactinterno;
    }

    /**
     * @param numFactinterno
     *            the numFactinterno to set
     */
    public void setNumFactinterno(Long numFactinterno) {
        this.numFactinterno = numFactinterno;
    }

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
     * @return the numLlamadas
     */
    public Long getNumLlamadas() {
        return numLlamadas;
    }

    /**
     * @param numLlamadas
     *            the numLlamadas to set
     */
    public void setNumLlamadas(Long numLlamadas) {
        this.numLlamadas = numLlamadas;
    }

    /**
     * @return the numSegundos
     */
    public Long getNumSegundos() {
        return numSegundos;
    }

    /**
     * @param numSegundos
     *            the numSegundos to set
     */
    public void setNumSegundos(Long numSegundos) {
        this.numSegundos = numSegundos;
    }

    /**
     * @return the impLlamada
     */
    public Double getImpLlamada() {
        return impLlamada;
    }

    /**
     * @param impLlamada
     *            the impLlamada to set
     */
    public void setImpLlamada(Double impLlamada) {
        this.impLlamada = impLlamada;
    }

    /**
     * @return the oldNumFactInterno
     */
    public Long getOldNumFactInterno() {
        return oldNumFactInterno;
    }

    /**
     * @param oldNumFactInterno
     *            the oldNumFactInterno to set
     */
    public void setOldNumFactInterno(Long oldNumFactInterno) {
        this.oldNumFactInterno = oldNumFactInterno;
    }

    /**
     * @return the numConexiones
     */
    public final Long getNumConexiones() {
        return numConexiones;
    }

    /**
     * @param numConexiones
     *            the numConexiones to set
     */
    public final void setNumConexiones(Long numConexiones) {
        this.numConexiones = numConexiones;
    }

    /**
     * @return the durLlamadas2
     */
    public final Long getDurLlamadas2() {
        return durLlamadas2;
    }

    /**
     * @param durLlamadas2
     *            the durLlamadas2 to set
     */
    public final void setDurLlamadas2(Long durLlamadas2) {
        this.durLlamadas2 = durLlamadas2;
    }

}