package es.gossan.gosbilling.tarificacion.ra.dto;

import jakarta.xml.bind.annotation.XmlRootElement;

import es.gossan.core.dto.BasicDTO;

@XmlRootElement
public class TipValorMKRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -9134791071998225933L;

    // id --> COD_TIP_VALOR
    private Integer indBolsa; // IND_BOLSA

    // description --> TXT_DESCRIPTION
    // name --> TXT_VALUE

    public TipValorMKRADTO() {
    }

    /**
     * @return the indBolsa
     */
    public Integer getIndBolsa() {
        return indBolsa;
    }

    /**
     * @param indBolsa
     *            the indBolsa to set
     */
    public void setIndBolsa(Integer indBolsa) {
        this.indBolsa = indBolsa;
    }

}
