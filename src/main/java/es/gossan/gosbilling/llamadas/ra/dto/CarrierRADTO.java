package es.gossan.gosbilling.llamadas.ra.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class CarrierRADTO extends BasicDTO {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -39173209497235022L;
    // id --> COD_CARRIER
    // name --> DES_CARRIER
    private ProductoGEDTO producto; // COD_PRODUCTO
    private String mail; // DIR_EMAIL
    /**
     * Indicador del Tipo de Tarificacisn I - Inicial U- Final P - Proporcional C-Cara B-barata
     */
    private String tipTarificacion; // TIP_TARIFICACION
    private Integer indGibraltar; // IND_GIBRALTAR

    public CarrierRADTO() {
        this(null);
    }

    public CarrierRADTO(Long id) {
        setId(id);
    }

    /**
     * @return the mail
     */
    public String getMail() {
        return mail;
    }

    /**
     * @param mail
     *            the mail to set
     */
    public void setMail(String mail) {
        this.mail = mail;
    }

    /**
     * @return the tipTarificacion
     */
    public String getTipTarificacion() {
        return tipTarificacion;
    }

    /**
     * @param tipTarificacion
     *            the tipTarificacion to set
     */
    public void setTipTarificacion(String tipTarificacion) {
        this.tipTarificacion = tipTarificacion;
    }

    /**
     * @return the indGibraltar
     */
    public Integer getIndGibraltar() {
        return indGibraltar;
    }

    /**
     * @param indGibraltar
     *            the indGibraltar to set
     */
    public void setIndGibraltar(Integer indGibraltar) {
        this.indGibraltar = indGibraltar;
    }

    /**
     * @return the producto
     */
    public ProductoGEDTO getProducto() {
        return producto;
    }

    /**
     * @param producto
     *            the producto to set
     */
    public void setProducto(ProductoGEDTO producto) {
        this.producto = producto;
    }

}