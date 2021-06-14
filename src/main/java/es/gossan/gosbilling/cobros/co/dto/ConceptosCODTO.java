package es.gossan.gosbilling.cobros.co.dto;

import es.gossan.core.dto.BasicDTO;

public class ConceptosCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6605872417585822198L;

    // COD_CONCEPTO --> id
    // TXT_CONCEPTO --> name (100char)
    private Long codTipoConcep;
    private Long ordCancelacion;

    public ConceptosCODTO() {
    }

    public ConceptosCODTO(Long id) {
        this();
        this.setId(id);
    }

    public ConceptosCODTO(Long id, String conepto) {
        this(id);
        this.setName(conepto);
    }

    /**
     * @return the codTipoConcep
     */
    public Long getCodTipoConcep() {
        return codTipoConcep;
    }

    /**
     * @param codTipoConcep
     *            the codTipoConcep to set
     */
    public void setCodTipoConcep(Long codTipoConcep) {
        this.codTipoConcep = codTipoConcep;
    }

    /**
     * @return the ordCancelacion
     */
    public Long getOrdCancelacion() {
        return ordCancelacion;
    }

    /**
     * @param ordCancelacion
     *            the ordCancelacion to set
     */
    public void setOrdCancelacion(Long ordCancelacion) {
        this.ordCancelacion = ordCancelacion;
    }

}
