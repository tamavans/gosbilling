package es.gossan.gosbilling.llamadas.ra.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class LlamadaCableMovilRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2509791086675475310L;

    private Long codAbonado;
    private Long codCarrier;
    private Long codCliente;
    private String codDistritodes;
    private String codDistritori;
    private Long codFranjahoraria;
    private String codNrn;
    private Long codPeriodo;
    private String codProvinciades;
    private String codProvinciaori;
    private String codTarifa;
    private Long codTipllamada;
    private String desDestino;
    private String durLlamada;
    private Date fecHastallam;
    private Date fecInillamada;
    private Date fecSistema;
    private Date fecTasacion;
    private Long impCoste;
    private Long impNeto;
    private Long impTarifa;
    private Long impVenta;
    private String nomUsuarora;
    private Long numBloque;
    private String numLlamado;
    private String numLlamante;
    private String tieInillamada;
    private String txtError;

    public LlamadaCableMovilRADTO() {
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
     * @return the codFranjahoraria
     */
    public Long getCodFranjahoraria() {
        return codFranjahoraria;
    }

    /**
     * @param codFranjahoraria
     *            the codFranjahoraria to set
     */
    public void setCodFranjahoraria(Long codFranjahoraria) {
        this.codFranjahoraria = codFranjahoraria;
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
     * @return the codTipllamada
     */
    public Long getCodTipllamada() {
        return codTipllamada;
    }

    /**
     * @param codTipllamada
     *            the codTipllamada to set
     */
    public void setCodTipllamada(Long codTipllamada) {
        this.codTipllamada = codTipllamada;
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
     * @return the fecSistema
     */
    public Date getFecSistema() {
        return fecSistema;
    }

    /**
     * @param fecSistema
     *            the fecSistema to set
     */
    public void setFecSistema(Date fecSistema) {
        this.fecSistema = fecSistema;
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
     * @return the impCoste
     */
    public Long getImpCoste() {
        return impCoste;
    }

    /**
     * @param impCoste
     *            the impCoste to set
     */
    public void setImpCoste(Long impCoste) {
        this.impCoste = impCoste;
    }

    /**
     * @return the impNeto
     */
    public Long getImpNeto() {
        return impNeto;
    }

    /**
     * @param impNeto
     *            the impNeto to set
     */
    public void setImpNeto(Long impNeto) {
        this.impNeto = impNeto;
    }

    /**
     * @return the impTarifa
     */
    public Long getImpTarifa() {
        return impTarifa;
    }

    /**
     * @param impTarifa
     *            the impTarifa to set
     */
    public void setImpTarifa(Long impTarifa) {
        this.impTarifa = impTarifa;
    }

    /**
     * @return the impVenta
     */
    public Long getImpVenta() {
        return impVenta;
    }

    /**
     * @param impVenta
     *            the impVenta to set
     */
    public void setImpVenta(Long impVenta) {
        this.impVenta = impVenta;
    }

    /**
     * @return the nomUsuarora
     */
    public String getNomUsuarora() {
        return nomUsuarora;
    }

    /**
     * @param nomUsuarora
     *            the nomUsuarora to set
     */
    public void setNomUsuarora(String nomUsuarora) {
        this.nomUsuarora = nomUsuarora;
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
     * @return the txtError
     */
    public String getTxtError() {
        return txtError;
    }

    /**
     * @param txtError
     *            the txtError to set
     */
    public void setTxtError(String txtError) {
        this.txtError = txtError;
    }

}