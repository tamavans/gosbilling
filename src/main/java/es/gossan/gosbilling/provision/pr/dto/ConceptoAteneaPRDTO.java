package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ConceptoAteneaPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -4638672162314044507L;

    private Long codConcepto;
    private String codAtenea;

    public Long getCodConcepto() {
        return codConcepto;
    }

    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    public String getCodAtenea() {
        return codAtenea;
    }

    public void setCodAtenea(String codAtenea) {
        this.codAtenea = codAtenea;
    }

}
