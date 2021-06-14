package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.llamadas.ra.dto.DesFranHorAsocRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;

public class AsigImportesRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3080457517417240333L;

    private PlanTarifRADTO plantarif; // long 3; Codigo de patron tarifario
    private TipLlamadaRADTO tipollamada; // Tipo de llamada
    private ProductoGEDTO producto; // Codigo del Producto
    private DesFranHorAsocRADTO franHorariaAsociada; // Codigo de franja horaria
    private FranConsumoRADTO consumo; // long:3; Codigo de franja de consumo
    private ClasTariOperRADTO tarifa; // 100; Codigo de la tarifa

    private Long codFraccionTarifa; // Para conocer la fraccion de la tarifa 1, al minuto 60,
    private Long codTipImporte; //
    private Double impFraccion; // Importe del abonado
    private Integer codVigencia; // Codigo de vigencia
    private Double numPorcentVenta; //
    private Double impFraccion2; // Importe2 para llamadas de larga duracion.

    // usamos el warpper para la pantalla de editar planes tarifarios, el boolean indica si el redondeo has sido procesado o no
    private WrapperDTO<RedondeoRADTO, Boolean> redondeo; // extra para la modificación.

    private boolean filtrarTipoLlamada = false;

    public AsigImportesRADTO() {
        // PK --> Plan, TipLlamada, FranjaHoraria, codTarifa, consumo, vigencia,tipImporte, codProducto
    }

    public AsigImportesRADTO(String codPlanTarif) {
        this.plantarif = new PlanTarifRADTO(codPlanTarif);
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
     * @return the tipollamada
     */
    public TipLlamadaRADTO getTipollamada() {
        return tipollamada;
    }

    /**
     * @param tipollamada
     *            the tipollamada to set
     */
    public void setTipollamada(TipLlamadaRADTO tipollamada) {
        this.tipollamada = tipollamada;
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
     * @return the franHorariaAsociada
     */
    public DesFranHorAsocRADTO getFranHorariaAsociada() {
        return franHorariaAsociada;
    }

    /**
     * @param franHorariaAsociada
     *            the franHorariaAsociada to set
     */
    public void setFranHorariaAsociada(DesFranHorAsocRADTO franHorariaAsociada) {
        this.franHorariaAsociada = franHorariaAsociada;
    }

    /**
     * @return the consumo
     */
    public FranConsumoRADTO getConsumo() {
        return consumo;
    }

    /**
     * @param consumo
     *            the consumo to set
     */
    public void setConsumo(FranConsumoRADTO consumo) {
        this.consumo = consumo;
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
     * @return the codFraccionTarifa
     */
    public Long getCodFraccionTarifa() {
        return codFraccionTarifa;
    }

    /**
     * @param codFraccionTarifa
     *            the codFraccionTarifa to set
     */
    public void setCodFraccionTarifa(Long codFraccionTarifa) {
        this.codFraccionTarifa = codFraccionTarifa;
    }

    /**
     * @return the codTipImporte
     */
    public Long getCodTipImporte() {
        return codTipImporte;
    }

    /**
     * @param codTipImporte
     *            the codTipImporte to set
     */
    public void setCodTipImporte(Long codTipImporte) {
        this.codTipImporte = codTipImporte;
    }

    /**
     * @return the impFraccion
     */
    public Double getImpFraccion() {
        return impFraccion;
    }

    /**
     * @param impFraccion
     *            the impFraccion to set
     */
    public void setImpFraccion(Double impFraccion) {
        this.impFraccion = impFraccion;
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
     * @return the numPorcentVenta
     */
    public Double getNumPorcentVenta() {
        return numPorcentVenta;
    }

    /**
     * @param numPorcentVenta
     *            the numPorcentVenta to set
     */
    public void setNumPorcentVenta(Double numPorcentVenta) {
        this.numPorcentVenta = numPorcentVenta;
    }

    /**
     * @return the impFraccion2
     */
    public Double getImpFraccion2() {
        return impFraccion2;
    }

    /**
     * @param impFraccion2
     *            the impFraccion2 to set
     */
    public void setImpFraccion2(Double impFraccion2) {
        this.impFraccion2 = impFraccion2;
    }

    /**
     * @return the filtrarTipoLlamada
     */
    public boolean isFiltrarTipoLlamada() {
        return filtrarTipoLlamada;
    }

    /**
     * @param filtrarTipoLlamada
     *            the filtrarTipoLlamada to set
     */
    public void setFiltrarTipoLlamada(boolean filtrarTipoLlamada) {
        this.filtrarTipoLlamada = filtrarTipoLlamada;
    }

    /**
     * @return the redondeo
     */
    public WrapperDTO<RedondeoRADTO, Boolean> getRedondeo() {
        return redondeo;
    }

    /**
     * @param redondeo
     *            the redondeo to set
     */
    public void setRedondeo(WrapperDTO<RedondeoRADTO, Boolean> redondeo) {
        this.redondeo = redondeo;
    }

}