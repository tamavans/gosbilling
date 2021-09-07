/**
 * 
 */
package es.gossan.gosbilling.tarificacion.ra.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class PlanTarifRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1392728555604140306L;
    /**
     * id --> no se usa el id
     * 
     * DES_PLANTARIF --> name
     * 
     */

    /**
     * id de la tabla
     */
    private String codPlantarif;

    private ProductoGEDTO producto;
    private Date fecDesde;// Fecha de Inicio de efectividad del Plan.
    private Date fecDesdeHasta;// Fecha filtro desde/hasta fecDesdeHAsta
    private Date fecHasta;// Fecha Hasta de efectividad del Plan.
    private Date fecHastaHasta;// fehca filtro desde/hata fecHasta
    private Double impCapacidad;// def:0
    private Integer indTarificacion; // def:0 #Tarifas de coste y venta, 1- Tarifa por porcentaje 2 - Tarifa por capacidad
    private Integer numSegundosLibres; // def: 0
    private Integer numUnidades;// def:0 # Numero de Unidades Libres por Plan.
    private TipPlanTarifRADTO tipPlanTarifRADTO; // TIP_PLANTARIF No VARCHAR2(10 BYTE) 4 Tipo de Plan Tarifario.
    private String tipUnidades; // def= T # Indicador para el tipo de unidades.

    private Integer indVisible;

    public PlanTarifRADTO() {
    }

    public PlanTarifRADTO(String id) {
        codPlantarif = id;
    }

    /**
     * @return the codPlantarif
     */
    public String getCodPlantarif() {
        return codPlantarif;
    }

    /**
     * @param codPlantarif
     *            the codPlantarif to set
     */
    public void setCodPlantarif(String codPlantarif) {
        this.codPlantarif = codPlantarif;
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
     * @return the impCapacidad
     */
    public Double getImpCapacidad() {
        return impCapacidad;
    }

    /**
     * @param impCapacidad
     *            the impCapacidad to set
     */
    public void setImpCapacidad(Double impCapacidad) {
        this.impCapacidad = impCapacidad;
    }

    /**
     * @return the indTarificacion
     */
    public Integer getIndTarificacion() {
        return indTarificacion;
    }

    /**
     * @param indTarificacion
     *            the indTarificacion to set
     */
    public void setIndTarificacion(Integer indTarificacion) {
        this.indTarificacion = indTarificacion;
    }

    /**
     * @return the numSegundosLibres
     */
    public Integer getNumSegundosLibres() {
        return numSegundosLibres;
    }

    /**
     * @param numSegundosLibres
     *            the numSegundosLibres to set
     */
    public void setNumSegundosLibres(Integer numSegundosLibres) {
        this.numSegundosLibres = numSegundosLibres;
    }

    /**
     * @return the numUnidades
     */
    public Integer getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(Integer numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the tipPlanTarifRADTO
     */
    public TipPlanTarifRADTO getTipPlanTarifRADTO() {
        return tipPlanTarifRADTO;
    }

    /**
     * @param tipPlanTarifRADTO
     *            the tipPlanTarifRADTO to set
     */
    public void setTipPlanTarifRADTO(TipPlanTarifRADTO tipPlanTarifRADTO) {
        this.tipPlanTarifRADTO = tipPlanTarifRADTO;
    }

    /**
     * @return the tipUnidades
     */
    public String getTipUnidades() {
        return tipUnidades;
    }

    /**
     * @param tipUnidades
     *            the tipUnidades to set
     */
    public void setTipUnidades(String tipUnidades) {
        this.tipUnidades = tipUnidades;
    }

    /**
     * @return the fecDesdeHasta
     */
    public Date getFecDesdeHasta() {
        return fecDesdeHasta;
    }

    /**
     * @param fecDesdeHasta
     *            the fecDesdeHasta to set
     */
    public void setFecDesdeHasta(Date fecDesdeHasta) {
        this.fecDesdeHasta = fecDesdeHasta;
    }

    /**
     * @return the fecHastaHasta
     */
    public Date getFecHastaHasta() {
        return fecHastaHasta;
    }

    /**
     * @param fecHastaHasta
     *            the fecHastaHasta to set
     */
    public void setFecHastaHasta(Date fecHastaHasta) {
        this.fecHastaHasta = fecHastaHasta;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }
}
