/**
 * 
 */
package es.gossan.gosbilling.ge.dto;

import es.gossan.core.dto.BasicDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TipoImpresionGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3978821589127322226L;
    /**
     * COD_TIPO_IMPRESION --> id
     * 
     * DES_TIPO_IMPRESION --> name
     */

    private Integer indEntrega;
    private String txtFichero;

    public TipoImpresionGEDTO() {
    }

    public TipoImpresionGEDTO(Long id, String name) {
        super.setId(id);
        super.setName(name);
    }

    /**
     * @return the indEntrega
     */
    public Integer getIndEntrega() {
        return indEntrega;
    }

    /**
     * @param indEntrega
     *            the indEntrega to set
     */
    public void setIndEntrega(Integer indEntrega) {
        this.indEntrega = indEntrega;
    }

    /**
     * @return the txtFichero
     */
    public String getTxtFichero() {
        return txtFichero;
    }

    /**
     * @param txtFichero
     *            the txtFichero to set
     */
    public void setTxtFichero(String txtFichero) {
        this.txtFichero = txtFichero;
    }

}
