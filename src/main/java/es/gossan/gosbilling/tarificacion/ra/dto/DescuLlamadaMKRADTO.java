package es.gossan.gosbilling.tarificacion.ra.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.llamadas.ra.dto.DesFranHorAsocRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;

public class DescuLlamadaMKRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2369890424757477600L;

    /*
     * TipValor
     * 
     * 0 --> Porcentaje,
     * 
     * caso especial 0 y tip_llamada -1 --> aplica la bolsa consumo mínimo
     * 
     * 1 --> Importe
     * 
     * 2 --> Bolsa (Aplica la bolsa)
     * 
     * 3 --> Aplica a todos los abonados del clientes
     * 
     * 4 --> Sólo sábados y domingos
     * 
     * 5 --> Sólo sábados y domingos a todos los abonados del clientes
     * 
     * 6 --> laborables aplica la bolsa los días laborables
     * 
     * 7 --> Importe más establecimiento Plan tarifario
     * 
     * 8 --> Importe más establecimiento de pantalla
     * 
     * 9 --> Bolsa + importe con establecimiento en pantlla (Se aplica cuando la bolsa se acaba)
     * 
     * 10 --> Integrados Extra: bolsa específica, 10 minutos diarios y 120 los fines de semana
     */

    private BolsasMKRADTO bolsa; // codBolsa;
    private DesFranHorAsocRADTO franjaHoraria;// codFranhorasoc; // franja
    private PatDescuLlamMKRADTO patronDescuento; // Long codPatronDescuento y String codPlantarif;
    private TipLlamadaRADTO tipoLlamada; // Long codTipllamada;
    private Date fecDesde;
    private Date fecHasta;
    private Double impDescuento;
    private Double impEstablecimiento;
    private String numPrefijo; // 18 char // prefijo / Numero de telefono sobre el que se hace el descuento
    private TipValorMKRADTO tipValor;

    // private Integer tipValor; // Indicador de si el valor es por porcentaje (0) o importe (1)

    // name --> private String txtDescuento;

    private boolean modificado; // indica que se ha modificado el dto

    public DescuLlamadaMKRADTO() {
    }

    /**
     * @return the bolsa
     */
    public BolsasMKRADTO getBolsa() {
        return bolsa;
    }

    /**
     * @param bolsa
     *            the bolsa to set
     */
    public void setBolsa(BolsasMKRADTO bolsa) {
        this.bolsa = bolsa;
    }

    /**
     * @return the patronDescuento
     */
    public PatDescuLlamMKRADTO getPatronDescuento() {
        return patronDescuento;
    }

    /**
     * @param patronDescuento
     *            the patronDescuento to set
     */
    public void setPatronDescuento(PatDescuLlamMKRADTO patronDescuento) {
        this.patronDescuento = patronDescuento;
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
     * @return the impDescuento
     */
    public Double getImpDescuento() {
        return impDescuento;
    }

    /**
     * @param impDescuento
     *            the impDescuento to set
     */
    public void setImpDescuento(Double impDescuento) {
        this.impDescuento = impDescuento;
    }

    /**
     * @return the impEstablecimiento
     */
    public Double getImpEstablecimiento() {
        return impEstablecimiento;
    }

    /**
     * @param impEstablecimiento
     *            the impEstablecimiento to set
     */
    public void setImpEstablecimiento(Double impEstablecimiento) {
        this.impEstablecimiento = impEstablecimiento;
    }

    /**
     * @return the numPrefijo
     */
    public String getNumPrefijo() {
        return numPrefijo;
    }

    /**
     * @param numPrefijo
     *            the numPrefijo to set
     */
    public void setNumPrefijo(String numPrefijo) {
        this.numPrefijo = numPrefijo;
    }

    /**
     * @return the franjaHoraria
     */
    public DesFranHorAsocRADTO getFranjaHoraria() {
        return franjaHoraria;
    }

    /**
     * @param franjaHoraria
     *            the franjaHoraria to set
     */
    public void setFranjaHoraria(DesFranHorAsocRADTO franjaHoraria) {
        this.franjaHoraria = franjaHoraria;
    }

    //
    // /**
    // * @return the tipValor
    // */
    // public Integer getTipValor() {
    // return tipValor;
    // }
    //
    // /**
    // * @param tipValor
    // * the tipValor to set
    // */
    // public void setTipValor(Integer tipValor) {
    // this.tipValor = tipValor;
    // }
    //
    //
    // /**
    // * @return the bTipValor
    // */
    // public Boolean getbTipValor() {
    // return tipValor != null && tipValor.intValue() == 1;
    // }
    //
    // /**
    // * @param bTipValor
    // * the bTipValor to set
    // */
    // public void setbTipValor(Boolean bTipValor) {
    // tipValor = Boolean.TRUE.equals(bTipValor) ? 1 : 0;
    // }

    /**
     * @return the tipValor
     */
    public TipValorMKRADTO getTipValor() {
        return tipValor;
    }

    /**
     * @param tipValor
     *            the tipValor to set
     */
    public void setTipValor(TipValorMKRADTO tipValor) {
        this.tipValor = tipValor;
    }

    /**
     * @return the modificado
     */
    public boolean isModificado() {
        return modificado;
    }

    /**
     * @param modificado
     *            the modificado to set
     */
    public void setModificado(boolean modificado) {
        this.modificado = modificado;
    }

}