package es.gossan.gosbilling.direccion.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class LocalidadGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3531753548619671391L;

    /**
     * pais
     */
    private PaisGEDTO paisGEDTO;
    /**
     * provincia
     */
    private ProvinciaGEDTO provinciaGEDTO;

    /**
     * codigo postal
     */
    private String postalCode;

    public LocalidadGEDTO() {
    }

    public LocalidadGEDTO(Long cod) {
        this();
        setId(cod);
    }

    public LocalidadGEDTO(Long cod, String postalcode, String name) {
        this();
        setId(cod);
        setName(name);
        this.postalCode = postalcode;
    }

    public LocalidadGEDTO(Long cod, ProvinciaGEDTO province, PaisGEDTO country, String postalcode, String name) {
        this(cod, postalcode, name);
        this.provinciaGEDTO = province;
        this.paisGEDTO = country;
    }

    public LocalidadGEDTO(Long cod, Long codProvince, Long codCountry, String postalcode, String name) {
        this(cod, new ProvinciaGEDTO(codProvince, codCountry, "", null), new PaisGEDTO(codCountry, "", null), postalcode, name);
    }

    /**
     * @return the paisGEDTO
     */
    public PaisGEDTO getPaisGEDTO() {
        return paisGEDTO;
    }

    /**
     * @param paisGEDTO
     *            the paisGEDTO to set
     */
    public void setPaisGEDTO(PaisGEDTO paisGEDTO) {
        this.paisGEDTO = paisGEDTO;
    }

    /**
     * @return the provinciaGEDTO
     */
    public ProvinciaGEDTO getProvinciaGEDTO() {
        return provinciaGEDTO;
    }

    /**
     * @param provinciaGEDTO
     *            the provinciaGEDTO to set
     */
    public void setProvinciaGEDTO(ProvinciaGEDTO provinciaGEDTO) {
        this.provinciaGEDTO = provinciaGEDTO;
    }

    /**
     * @return the postalCode
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * @param postalCode
     *            the postalCode to set
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

}
