package es.gossan.gosbilling.tarificacion.ra.dto;

import es.gossan.core.dto.BasicDTO;

public class TipPlanTarifRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 257364240953709464L;

    private String tipPlanTarif; // cod --> Tipo de patron tarifiario para telefonia fija

    // name --> DES_TIPPLANTAR #Descripcion del tipo de patron tarifario

    public TipPlanTarifRADTO() {
    }

    /**
     * @return the tipPlanTarif
     */
    public String getTipPlanTarif() {
        return tipPlanTarif;
    }

    /**
     * @param tipPlanTarif
     *            the tipPlanTarif to set
     */
    public void setTipPlanTarif(String tipPlanTarif) {
        this.tipPlanTarif = tipPlanTarif;
    }

}