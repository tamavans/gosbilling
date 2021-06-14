/**
 * 
 */
package es.gossan.gosbilling.clientes.cc.dto;

import es.gossan.core.dto.BasicDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TipoIdentificadorCCDTO extends BasicDTO {
    /**
     * 
     */
    private static final long serialVersionUID = 960550621607812297L;

    /**
     * id --> COD_TIPO_IDENT
     * 
     ** name --> TXT_TIPO_IDENT
     */

    public TipoIdentificadorCCDTO() {
    }

    public TipoIdentificadorCCDTO(Long id, String name) {
        super.setId(id);
        super.setName(name);
    }
}
