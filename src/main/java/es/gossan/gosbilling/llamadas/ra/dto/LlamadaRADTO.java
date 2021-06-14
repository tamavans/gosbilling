package es.gossan.gosbilling.llamadas.ra.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class LlamadaRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 2168143501374791430L;

    private String numLlamante; // Numero de telefono que llama
    private String numLlamado; // Numero de telefono al que se llama
    private Date fecInillamada;
    private String tieInillamada; // Inicio de la llamada
    private String durLlamada; // Duracion de la llamada
    private Double durLlamada2; // Duracion de la llamada
    private Long codPeriodo; // Codigo de periodo
    private String codProvinciaori; // Provincia origen de la llamada
    private String codDistritori; // Distrito origen de la llamada
    private Date fecHastallam;
    private Long codAbonado; // Codigo de abonado
    private Long codCliente; // Codigo de cliente
    private String codTarifa; // Codigo de tarifa
    private String codProvinciades; // Codigo de provincia destino de la llamada
    private String codDistritodes; // Codigo de distrito destino de la llamada
    private String desDestino; // Descripcion del Destino
    private Double impVenta; // Importe de la llamada para loop
    private Double impCoste; // Importe de la llamada
    private Double impNeto; // Importe de la llamada
    private Long codCarrier; // Codigo de carrier
    private Date fecTasacion; // Fecha de Tasacion
    // private Long codTipllamada;
    private TipLlamadaRADTO tipoLlamada;
    private Long numBloque;
    // private Long codFranjahoraria;
    private DesFranHorAsocRADTO franjaHoraria;
    private Double impTarifa;
    private String codNrn;
    private Double impPrue;

    private List<Long> periodosFiltrar;

    public LlamadaRADTO() {
    }

    /**
     * @return the numLlamante
     */
    public String getNumLlamante() {
        return numLlamante;
    }

    /**
     * @param numLlamante
     *            the numLlamante to set
     */
    public void setNumLlamante(String numLlamante) {
        this.numLlamante = numLlamante;
    }

    /**
     * @return the numLlamado
     */
    public String getNumLlamado() {
        return numLlamado;
    }

    /**
     * @param numLlamado
     *            the numLlamado to set
     */
    public void setNumLlamado(String numLlamado) {
        this.numLlamado = numLlamado;
    }

    /**
     * @return the fecInillamada
     */
    public Date getFecInillamada() {
        return fecInillamada;
    }

    /**
     * @param fecInillamada
     *            the fecInillamada to set
     */
    public void setFecInillamada(Date fecInillamada) {
        this.fecInillamada = fecInillamada;
    }

    /**
     * @return the tieInillamada
     */
    public String getTieInillamada() {
        return tieInillamada;
    }

    /**
     * @param tieInillamada
     *            the tieInillamada to set
     */
    public void setTieInillamada(String tieInillamada) {
        this.tieInillamada = tieInillamada;
    }

    /**
     * @return the durLlamada
     */
    public String getDurLlamada() {
        return durLlamada;
    }

    /**
     * @param durLlamada
     *            the durLlamada to set
     */
    public void setDurLlamada(String durLlamada) {
        this.durLlamada = durLlamada;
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
     * @return the codProvinciaori
     */
    public String getCodProvinciaori() {
        return codProvinciaori;
    }

    /**
     * @param codProvinciaori
     *            the codProvinciaori to set
     */
    public void setCodProvinciaori(String codProvinciaori) {
        this.codProvinciaori = codProvinciaori;
    }

    /**
     * @return the codDistritori
     */
    public String getCodDistritori() {
        return codDistritori;
    }

    /**
     * @param codDistritori
     *            the codDistritori to set
     */
    public void setCodDistritori(String codDistritori) {
        this.codDistritori = codDistritori;
    }

    /**
     * @return the fecHastallam
     */
    public Date getFecHastallam() {
        return fecHastallam;
    }

    /**
     * @param fecHastallam
     *            the fecHastallam to set
     */
    public void setFecHastallam(Date fecHastallam) {
        this.fecHastallam = fecHastallam;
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
     * @return the codTarifa
     */
    public String getCodTarifa() {
        return codTarifa;
    }

    /**
     * @param codTarifa
     *            the codTarifa to set
     */
    public void setCodTarifa(String codTarifa) {
        this.codTarifa = codTarifa;
    }

    /**
     * @return the codProvinciades
     */
    public String getCodProvinciades() {
        return codProvinciades;
    }

    /**
     * @param codProvinciades
     *            the codProvinciades to set
     */
    public void setCodProvinciades(String codProvinciades) {
        this.codProvinciades = codProvinciades;
    }

    /**
     * @return the codDistritodes
     */
    public String getCodDistritodes() {
        return codDistritodes;
    }

    /**
     * @param codDistritodes
     *            the codDistritodes to set
     */
    public void setCodDistritodes(String codDistritodes) {
        this.codDistritodes = codDistritodes;
    }

    /**
     * @return the desDestino
     */
    public String getDesDestino() {
        return desDestino;
    }

    /**
     * @param desDestino
     *            the desDestino to set
     */
    public void setDesDestino(String desDestino) {
        this.desDestino = desDestino;
    }

    /**
     * @return the impVenta
     */
    public Double getImpVenta() {
        return impVenta;
    }

    /**
     * @param impVenta
     *            the impVenta to set
     */
    public void setImpVenta(Double impVenta) {
        this.impVenta = impVenta;
    }

    /**
     * @return the impCoste
     */
    public Double getImpCoste() {
        return impCoste;
    }

    /**
     * @param impCoste
     *            the impCoste to set
     */
    public void setImpCoste(Double impCoste) {
        this.impCoste = impCoste;
    }

    /**
     * @return the impNeto
     */
    public Double getImpNeto() {
        return impNeto;
    }

    /**
     * @param impNeto
     *            the impNeto to set
     */
    public void setImpNeto(Double impNeto) {
        this.impNeto = impNeto;
    }

    /**
     * @return the codCarrier
     */
    public Long getCodCarrier() {
        return codCarrier;
    }

    /**
     * @param codCarrier
     *            the codCarrier to set
     */
    public void setCodCarrier(Long codCarrier) {
        this.codCarrier = codCarrier;
    }

    /**
     * @return the fecTasacion
     */
    public Date getFecTasacion() {
        return fecTasacion;
    }

    /**
     * @param fecTasacion
     *            the fecTasacion to set
     */
    public void setFecTasacion(Date fecTasacion) {
        this.fecTasacion = fecTasacion;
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
     * @return the numBloque
     */
    public Long getNumBloque() {
        return numBloque;
    }

    /**
     * @param numBloque
     *            the numBloque to set
     */
    public void setNumBloque(Long numBloque) {
        this.numBloque = numBloque;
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

    /**
     * @return the impTarifa
     */
    public Double getImpTarifa() {
        return impTarifa;
    }

    /**
     * @param impTarifa
     *            the impTarifa to set
     */
    public void setImpTarifa(Double impTarifa) {
        this.impTarifa = impTarifa;
    }

    /**
     * @return the codNrn
     */
    public String getCodNrn() {
        return codNrn;
    }

    /**
     * @param codNrn
     *            the codNrn to set
     */
    public void setCodNrn(String codNrn) {
        this.codNrn = codNrn;
    }

    /**
     * @return the impPrue
     */
    public Double getImpPrue() {
        return impPrue;
    }

    /**
     * @param impPrue
     *            the impPrue to set
     */
    public void setImpPrue(Double impPrue) {
        this.impPrue = impPrue;
    }

    /**
     * @return the durLlamada2
     */
    public Double getDurLlamada2() {
        return durLlamada2;
    }

    /**
     * @param durLlamada2
     *            the durLlamada2 to set
     */
    public void setDurLlamada2(Double durLlamada2) {
        this.durLlamada2 = durLlamada2;
    }

    public List<Long> getPeriodosFiltrar() {
        return periodosFiltrar;
    }

    public void setPeriodosFiltrar(List<Long> periodosFiltrar) {
        this.periodosFiltrar = periodosFiltrar;
    }

}