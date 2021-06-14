package es.gossan.gosbilling.llamadas.ra.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class AnomaliaRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 695991302155963914L;

    private Long codAnomalia;

    private Long codCarrier;
    private String numBloque;
    private Date fecInitasa;
    private Long numIntentostar;
    private Integer indModoanomalia;
    private String horInicio;
    private String tieDuracion;
    private Integer indNumeros;
    private String numMovil1;
    private String numMovil2;
    private Long numCalltype;
    private String txtNrn;
    private String codTarifa;
    private String txtOrigen;
    private Long codAnomaliaDestino;

    private Date fecDesde;
    private Date fecHasta;

    // parametro para crear anomalia a partir del cliente.
    private Long codCliente;

    private Long limit;

    public AnomaliaRADTO() {
    }

    public AnomaliaRADTO(Long codAnomalia, Long codCarrier) {
        this();
        this.codAnomalia = codAnomalia;
        this.codCarrier = codCarrier;
    }

    public AnomaliaRADTO(Long codAnomalia, Long codAnomaliaDestino, Long codCarrier, Long limit) {
        this();
        this.codAnomalia = codAnomalia;
        this.codAnomaliaDestino = codAnomaliaDestino;
        this.codCarrier = codCarrier;
        this.limit = limit;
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
     * @return the numBloque
     */
    public String getNumBloque() {
        return numBloque;
    }

    /**
     * @param numBloque
     *            the numBloque to set
     */
    public void setNumBloque(String numBloque) {
        this.numBloque = numBloque;
    }

    /**
     * @return the fecInitasa
     */
    public Date getFecInitasa() {
        return fecInitasa;
    }

    /**
     * @param fecInitasa
     *            the fecInitasa to set
     */
    public void setFecInitasa(Date fecInitasa) {
        this.fecInitasa = fecInitasa;
    }

    /**
     * @return the numIntentostar
     */
    public Long getNumIntentostar() {
        return numIntentostar;
    }

    /**
     * @param numIntentostar
     *            the numIntentostar to set
     */
    public void setNumIntentostar(Long numIntentostar) {
        this.numIntentostar = numIntentostar;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the indModoanomalia
     */
    public Integer getIndModoanomalia() {
        return indModoanomalia;
    }

    /**
     * @param indModoanomalia
     *            the indModoanomalia to set
     */
    public void setIndModoanomalia(Integer indModoanomalia) {
        this.indModoanomalia = indModoanomalia;
    }

    /**
     * @return the horInicio
     */
    public String getHorInicio() {
        return horInicio;
    }

    /**
     * @param horInicio
     *            the horInicio to set
     */
    public void setHorInicio(String horInicio) {
        this.horInicio = horInicio;
    }

    /**
     * @return the tieDuracion
     */
    public String getTieDuracion() {
        return tieDuracion;
    }

    /**
     * @param tieDuracion
     *            the tieDuracion to set
     */
    public void setTieDuracion(String tieDuracion) {
        this.tieDuracion = tieDuracion;
    }

    /**
     * @return the indNumeros
     */
    public Integer getIndNumeros() {
        return indNumeros;
    }

    /**
     * @param indNumeros
     *            the indNumeros to set
     */
    public void setIndNumeros(Integer indNumeros) {
        this.indNumeros = indNumeros;
    }

    /**
     * @return the numMovil1
     */
    public String getNumMovil1() {
        return numMovil1;
    }

    /**
     * @param numMovil1
     *            the numMovil1 to set
     */
    public void setNumMovil1(String numMovil1) {
        this.numMovil1 = numMovil1;
    }

    /**
     * @return the numMovil2
     */
    public String getNumMovil2() {
        return numMovil2;
    }

    /**
     * @param numMovil2
     *            the numMovil2 to set
     */
    public void setNumMovil2(String numMovil2) {
        this.numMovil2 = numMovil2;
    }

    /**
     * @return the numCalltype
     */
    public Long getNumCalltype() {
        return numCalltype;
    }

    /**
     * @param numCalltype
     *            the numCalltype to set
     */
    public void setNumCalltype(Long numCalltype) {
        this.numCalltype = numCalltype;
    }

    /**
     * @return the txtNrn
     */
    public String getTxtNrn() {
        return txtNrn;
    }

    /**
     * @param txtNrn
     *            the txtNrn to set
     */
    public void setTxtNrn(String txtNrn) {
        this.txtNrn = txtNrn;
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
     * @return the txtOrigen
     */
    public String getTxtOrigen() {
        return txtOrigen;
    }

    /**
     * @param txtOrigen
     *            the txtOrigen to set
     */
    public void setTxtOrigen(String txtOrigen) {
        this.txtOrigen = txtOrigen;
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

    public Long getCodAnomaliaDestino() {
        return codAnomaliaDestino;
    }

    public void setCodAnomaliaDestino(Long codAnomaliaDestino) {
        this.codAnomaliaDestino = codAnomaliaDestino;
    }

    public Long getCodAnomalia() {
        return codAnomalia;
    }

    public void setCodAnomalia(Long codAnomalia) {
        this.codAnomalia = codAnomalia;
    }

    public Long getLimit() {
        return limit;
    }

    public void setLimit(Long limit) {
        this.limit = limit;
    }
}