/**
 * 
 */
package es.gossan.gosbilling.ge.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TecnologiaGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7950095958923663831L;

    /**
     * COD_TECNOLOGIA --> id
     * 
     * 
     * DES_TECNOLOGIA --> name
     */
    private String desKrill;
    private List<AtributosDTO> atributos;

    public TecnologiaGEDTO() {
    }

    public TecnologiaGEDTO(Long id) {
        super.setId(id);
    }

    public List<AtributosDTO> getAtributos() {
        return atributos;
    }

    public void setAtributos(List<AtributosDTO> atributos) {
        this.atributos = atributos;
    }

    public String getDesKrill() {
        return desKrill;
    }

    public void setDesKrill(String desKrill) {
        this.desKrill = desKrill;
    }

}
