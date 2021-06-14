package es.gossan.gosbilling.direccion.ge.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public class CodigoPostalGEDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 6513535995377097932L;

    private String codPostal;
    private LocalidadGEDTO localidadGEDTO;
    private FelixPRDTO felixPRDTO;

    public CodigoPostalGEDTO() {

    }

    public LocalidadGEDTO getLocalidadGEDTO() {
        return localidadGEDTO;
    }

    public void setLocalidadGEDTO(LocalidadGEDTO localidadGEDTO) {
        this.localidadGEDTO = localidadGEDTO;
    }

    public FelixPRDTO getFelixPRDTO() {
        return felixPRDTO;
    }

    public void setFelixPRDTO(FelixPRDTO felixPRDTO) {
        this.felixPRDTO = felixPRDTO;
    }

    public String getCodPostal() {
        return codPostal;
    }

    public void setCodPostal(String codPostal) {
        this.codPostal = codPostal;
    }
}
