package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class CargosBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7418608409698302487L;

    private Long codAbonado;
    private Long codCliente;
    private ConceptosBIDTO concepto; // private Long codConcepto;
    private Long codConceptorel;
    private Long codCtodto;
    private Long codModulo;
    private PeriodosBIDTO periodo; // private Long codPeriodo;
    private Date fecCargos;
    private Double impCargo;
    private Integer indDebe;
    private Integer indFacturable;
    private String nomUsuarora;
    private Long numCargo;
    // private Long numEjecucion; --> id
    private Long numFactinterno;
    private Long oldNumFactinterno;
    private Double numUnidades;
    private String tipDto;
    private String txtConcepto;
    private Double valDto;
    private Long codArticulo;
    private Long codAlmacen;

    public CargosBIDTO() {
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
     * @return the concepto
     */
    public ConceptosBIDTO getConcepto() {
        return concepto;
    }

    /**
     * @param concepto
     *            the concepto to set
     */
    public void setConcepto(ConceptosBIDTO concepto) {
        this.concepto = concepto;
    }

    /**
     * @return the codConceptorel
     */
    public Long getCodConceptorel() {
        return codConceptorel;
    }

    /**
     * @param codConceptorel
     *            the codConceptorel to set
     */
    public void setCodConceptorel(Long codConceptorel) {
        this.codConceptorel = codConceptorel;
    }

    /**
     * @return the codCtodto
     */
    public Long getCodCtodto() {
        return codCtodto;
    }

    /**
     * @param codCtodto
     *            the codCtodto to set
     */
    public void setCodCtodto(Long codCtodto) {
        this.codCtodto = codCtodto;
    }

    /**
     * @return the codModulo
     */
    public Long getCodModulo() {
        return codModulo;
    }

    /**
     * @param codModulo
     *            the codModulo to set
     */
    public void setCodModulo(Long codModulo) {
        this.codModulo = codModulo;
    }

    /**
     * @return the periodo
     */
    public PeriodosBIDTO getPeriodo() {
        return periodo;
    }

    /**
     * @param periodo
     *            the periodo to set
     */
    public void setPeriodo(PeriodosBIDTO periodo) {
        this.periodo = periodo;
    }

    /**
     * @return the fecCargos
     */
    public Date getFecCargos() {
        return fecCargos;
    }

    /**
     * @param fecCargos
     *            the fecCargos to set
     */
    public void setFecCargos(Date fecCargos) {
        this.fecCargos = fecCargos;
    }

    /**
     * @return the impCargo
     */
    public Double getImpCargo() {
        return impCargo;
    }

    /**
     * @param impCargo
     *            the impCargo to set
     */
    public void setImpCargo(Double impCargo) {
        this.impCargo = impCargo;
    }

    /**
     * @return the indDebe
     */
    public Integer getIndDebe() {
        return indDebe;
    }

    /**
     * @param indDebe
     *            the indDebe to set
     */
    public void setIndDebe(Integer indDebe) {
        this.indDebe = indDebe;
    }

    /**
     * @return the indFacturable
     */
    public Integer getIndFacturable() {
        return indFacturable;
    }

    /**
     * @param indFacturable
     *            the indFacturable to set
     */
    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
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
     * @return the odlNumFactinterno
     */
    public Long getOldNumFactinterno() {
        return oldNumFactinterno;
    }

    /**
     * @param odlNumFactinterno
     *            the odlNumFactinterno to set
     */
    public void setOldNumFactinterno(Long oldNumFactinterno) {
        this.oldNumFactinterno = oldNumFactinterno;
    }

    /**
     * @return the numCargo
     */
    public Long getNumCargo() {
        return numCargo;
    }

    /**
     * @param numCargo
     *            the numCargo to set
     */
    public void setNumCargo(Long numCargo) {
        this.numCargo = numCargo;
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
     * @return the numUnidades
     */
    public Double getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the tipDto
     */
    public String getTipDto() {
        return tipDto;
    }

    /**
     * @param tipDto
     *            the tipDto to set
     */
    public void setTipDto(String tipDto) {
        this.tipDto = tipDto;
    }

    /**
     * @return the txtConcepto
     */
    public String getTxtConcepto() {
        return txtConcepto;
    }

    /**
     * @param txtConcepto
     *            the txtConcepto to set
     */
    public void setTxtConcepto(String txtConcepto) {
        this.txtConcepto = txtConcepto;
    }

    /**
     * @return the valDto
     */
    public Double getValDto() {
        return valDto;
    }

    /**
     * @param valDto
     *            the valDto to set
     */
    public void setValDto(Double valDto) {
        this.valDto = valDto;
    }

    /**
     * @return the codArticulo
     */
    public final Long getCodArticulo() {
        return codArticulo;
    }

    /**
     * @param codArticulo
     *            the codArticulo to set
     */
    public final void setCodArticulo(Long codArticulo) {
        this.codArticulo = codArticulo;
    }

    /**
     * @return the codAlmacen
     */
    public final Long getCodAlmacen() {
        return codAlmacen;
    }

    /**
     * @param codAlmacen
     *            the codAlmacen to set
     */
    public final void setCodAlmacen(Long codAlmacen) {
        this.codAlmacen = codAlmacen;
    }

}