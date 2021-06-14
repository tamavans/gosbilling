package es.gossan.gosbilling.cobros.devoluciones.co.dto;

public class ContextoDevolucionDTO {
    private String fileName;
    private Boolean validateCodRemesa;
    private Boolean validateRefereciaSEPA;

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
