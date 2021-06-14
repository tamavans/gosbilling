package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class FranConsumoRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3710462763373323913L;

    private PlanTarifRADTO plantarif; // COD_PLANTARIF VARCHAR2(3 CHAR)
    private String codFranCons; // COD_FRANCONS VARCHAR2(3 CHAR)
    // name ---> DES_FRANCONS VARCHAR2(35 CHAR)
    private Long minDesde; // MIN_DESDE NUMBER(6,0)
    private Long minHasta; // MIN_HASTA NUMBER(6,0)
    private ProductoGEDTO producto;
    private ClasTariOperRADTO tarifa; // COD_TARIFA VARCHAR2(100 CHAR)

    public FranConsumoRADTO() {
        this(null, null);
    }

    public FranConsumoRADTO(String codFranCons, String descFranCons) {
        this.codFranCons = codFranCons;
        super.setName(descFranCons);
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
     * @return the codFranCons
     */
    public String getCodFranCons() {
        return codFranCons;
    }

    /**
     * @param codFranCons
     *            the codFranCons to set
     */
    public void setCodFranCons(String codFranCons) {
        this.codFranCons = codFranCons;
    }

    /**
     * @return the minDesde
     */
    public Long getMinDesde() {
        return minDesde;
    }

    /**
     * @param minDesde
     *            the minDesde to set
     */
    public void setMinDesde(Long minDesde) {
        this.minDesde = minDesde;
    }

    /**
     * @return the minHasta
     */
    public Long getMinHasta() {
        return minHasta;
    }

    /**
     * @param minHasta
     *            the minHasta to set
     */
    public void setMinHasta(Long minHasta) {
        this.minHasta = minHasta;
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

}