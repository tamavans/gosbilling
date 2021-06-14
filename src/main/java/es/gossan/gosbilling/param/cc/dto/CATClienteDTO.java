package es.gossan.gosbilling.param.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class CATClienteDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5404387403885737516L;

    /**
     * Orden en el que se muestra.
     */
    private Integer order;
    /**
     * txtFichero
     */
    private String txtFichero;
    private String txtInforme;

    private Long codCliente;

    /**
     * xdefecto.
     */
    public CATClienteDTO() {
    }

    /**
     * solo codigo
     */
    public CATClienteDTO(Long id) {
        setId(id);

    }

    /**
     * x mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public CATClienteDTO(Long cod, String name, Integer order) {
        setId(cod);
        setName(name);
        this.order = order;
    }

    public CATClienteDTO setCodClienteObject(Long codCliente) {
        this.codCliente = codCliente;
        return this;
    }

    /**
     * @return the order
     */
    public Integer getOrder() {
        return order;
    }

    /**
     * @param order
     *            the order to set
     */
    public void setOrder(Integer order) {
        this.order = order;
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

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the txtInforme
     */
    public String getTxtInforme() {
        return txtInforme;
    }

    /**
     * @param txtInforme
     *            the txtInforme to set
     */
    public void setTxtInforme(String txtInforme) {
        this.txtInforme = txtInforme;
    }

}
