/**
 * 
 */
package es.gossan.gosbilling.ge.dto;

import es.gossan.core.dto.BasicDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TecnologiaAtributoGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8916586668032225020L;

    private Long codAtributo;
    private Long codTecnologia;

    public TecnologiaAtributoGEDTO() {
        super(null, null);
    }

    public TecnologiaAtributoGEDTO(Long t, Long a) {
        this.codTecnologia = t;
        this.codAtributo = a;
    }

    public TecnologiaAtributoGEDTO setCodAtributoObject(Long codAtributo) {
        this.codAtributo = codAtributo;
        return this;
    }

    public TecnologiaAtributoGEDTO setCodTecnologiaObject(Long codTecnologia) {
        this.codTecnologia = codTecnologia;
        return this;
    }

    public Long getCodAtributo() {
        return codAtributo;
    }

    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    public Long getCodTecnologia() {
        return codTecnologia;
    }

    public void setCodTecnologia(Long codTecnologia) {
        this.codTecnologia = codTecnologia;
    }

}
