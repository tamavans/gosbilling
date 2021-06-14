package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;

public class RedondeoRADTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 2511710069033999052L;

    private ProductoGEDTO producto;// COD_PRODUCTO NUMBER(10,0)
    private PlanTarifRADTO plantarif; // COD_PLANTARIF VARCHAR2(3 CHAR)
    private TipLlamadaRADTO tipoLlamada; // COD_TIPLLAMADA NUMBER(2,0)
    private Integer codVigencia; // COD_VIGENCIA NUMBER(2,0)
    private String tipRedondeo; // COD_TIPREDONDEO VARCHAR2(5 CHAR)
    private Double impEstablecimiento; // IMP_ESTABLECIMIENTO NUMBER(15,5)
    private FracSegundoRADTO segundo; // COD_SEGUNDO NUMBER(3,0)
    private Integer tipoImporte;// COD_TIP_IMPORTE NUMBER(10,0)
    private ClasTariOperRADTO tarifa; // COD_TARIFA VARCHAR2(100 CHAR)
    private Long codNRN; // COD_NRN NUMBER(10,0)

    private Double impGenerico;

    public RedondeoRADTO() {
        this((ProductoGEDTO) null, null, null, null, null);
    }

    public RedondeoRADTO(ProductoGEDTO p, PlanTarifRADTO plan, TipLlamadaRADTO tll, ClasTariOperRADTO tar, Integer codVigencia) {
        this.producto = p;
        this.plantarif = plan;
        this.tipoLlamada = tll;
        this.tarifa = tar;
    }

    public RedondeoRADTO(Long codProducto, String codPlanTarif, Long tipLlamada, String codTarifa, Integer codVigencia) {
        this(new ProductoGEDTO(codProducto), new PlanTarifRADTO(codPlanTarif), new TipLlamadaRADTO(tipLlamada), new ClasTariOperRADTO(codTarifa),
                codVigencia);
    }

    /**
     * @return the producto
     */
    public ProductoGEDTO getProducto() {
        return producto;
    }

    /**
     * @param producto
     *            the producto to set
     */
    public void setProducto(ProductoGEDTO producto) {
        this.producto = producto;
    }

    /**
     * @return the plantarif
     */
    public PlanTarifRADTO getPlantarif() {
        return plantarif;
    }

    /**
     * @param plantarif
     *            the plantarif to set
     */
    public void setPlantarif(PlanTarifRADTO plantarif) {
        this.plantarif = plantarif;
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
     * @return the codVigencia
     */
    public Integer getCodVigencia() {
        return codVigencia;
    }

    /**
     * @param codVigencia
     *            the codVigencia to set
     */
    public void setCodVigencia(Integer codVigencia) {
        this.codVigencia = codVigencia;
    }

    /**
     * @return the tipRedondeo
     */
    public String getTipRedondeo() {
        return tipRedondeo;
    }

    /**
     * @param tipRedondeo
     *            the tipRedondeo to set
     */
    public void setTipRedondeo(String tipRedondeo) {
        this.tipRedondeo = tipRedondeo;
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
     * @return the segundo
     */
    public FracSegundoRADTO getSegundo() {
        return segundo;
    }

    /**
     * @param segundo
     *            the segundo to set
     */
    public void setSegundo(FracSegundoRADTO segundo) {
        this.segundo = segundo;
    }

    /**
     * @return the tipoImporte
     */
    public Integer getTipoImporte() {
        return tipoImporte;
    }

    /**
     * @param tipoImporte
     *            the tipoImporte to set
     */
    public void setTipoImporte(Integer tipoImporte) {
        this.tipoImporte = tipoImporte;
    }

    /**
     * @return the tarifa
     */
    public ClasTariOperRADTO getTarifa() {
        return tarifa;
    }

    /**
     * @param tarifa
     *            the tarifa to set
     */
    public void setTarifa(ClasTariOperRADTO tarifa) {
        this.tarifa = tarifa;
    }

    /**
     * @return the codNRN
     */
    public Long getCodNRN() {
        return codNRN;
    }

    /**
     * @param codNRN
     *            the codNRN to set
     */
    public void setCodNRN(Long codNRN) {
        this.codNRN = codNRN;
    }

    /**
     * @return the impGenerico
     */
    public Double getImpGenerico() {
        return impGenerico;
    }

    /**
     * @param impGenerico
     *            the impGenerico to set
     */
    public void setImpGenerico(Double impGenerico) {
        this.impGenerico = impGenerico;
    }

}