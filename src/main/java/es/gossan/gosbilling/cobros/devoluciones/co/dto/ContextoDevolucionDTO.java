package es.gossan.gosbilling.cobros.devoluciones.co.dto;

import java.io.Serializable;

public class ContextoDevolucionDTO implements Serializable {

    private static final long serialVersionUID = -5795019150137873928L;

    private String fileName;
    private Boolean validateCodRemesa;
    private Boolean validateRefereciaSEPA;

    public ContextoDevolucionDTO() {

    }

    public ContextoDevolucionDTO(String fileName, Boolean validateCodRemesa, Boolean validateRefereciaSEPA) {
        this.fileName = fileName;
        this.validateCodRemesa = validateCodRemesa;
        this.validateRefereciaSEPA = validateRefereciaSEPA;
    }

    public String getFileName() {
        return fileName;
    }

    public Boolean getValidateCodRemesa() {
        return validateCodRemesa;
    }

    public Boolean getValidateRefereciaSEPA() {
        return validateRefereciaSEPA;
    }

}
