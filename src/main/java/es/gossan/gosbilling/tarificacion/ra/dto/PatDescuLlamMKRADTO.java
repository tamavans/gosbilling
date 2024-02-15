package es.gossan.gosbilling.tarificacion.ra.dto;

import java.util.List;

import jakarta.xml.bind.annotation.XmlTransient;

import es.gossan.core.dto.BasicDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class PatDescuLlamMKRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8673548230802713103L;

    private PlanTarifRADTO planTarifario;

    /**
     * COD_PATRON_DESCUENTO --> id
     * 
     * TXT_PATRON_DESCUENTO --> name
     */
    // Es lo que se usa en IBI para decir cuanto cuesta ese descuento tarifario, un dato estadístico.
    private Double impPrecio;
    private Integer indVisible;
    /**
     * se marca como transiente para evitar ciclos.
     */
    @XmlTransient
    private List<DescuLlamadaMKRADTO> descuentos;

    public PatDescuLlamMKRADTO() {
    }

    public PatDescuLlamMKRADTO(Long codPatron, String codPlan) {
        this.setId(codPatron);
        setPlanTarifario(new PlanTarifRADTO(codPlan));
    }

    /**
     * @return the planTarifario
     */
    public PlanTarifRADTO getPlanTarifario() {
        return planTarifario;
    }

    /**
     * @param planTarifario
     *            the planTarifario to set
     */
    public void setPlanTarifario(PlanTarifRADTO planTarifario) {
        this.planTarifario = planTarifario;
    }

    /**
     * @return the descuentos
     */
    @XmlTransient
    public List<DescuLlamadaMKRADTO> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<DescuLlamadaMKRADTO> descuentos) {
        this.descuentos = descuentos;
    }

    /**
     * @return the impPrecio
     */
    public final Double getImpPrecio() {
        return impPrecio;
    }

    /**
     * @param impPrecio
     *            the impPrecio to set
     */
    public final void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public Boolean getbVisible() {
        return indVisible != null && indVisible.intValue() == 1;
    }

    /**
     * @param bMostrar
     *            the bMostrar to set
     */
    public void setbVisible(Boolean bVisible) {
        this.indVisible = Boolean.TRUE.equals(bVisible) ? 1 : 0;
    }
}
