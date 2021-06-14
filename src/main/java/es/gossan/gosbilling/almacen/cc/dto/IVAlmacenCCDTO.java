package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class IVAlmacenCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6231291610349413855L;

    private transient Long codArticulo;

    /**
     * xdefecto
     */
    public IVAlmacenCCDTO() {

    }

    public IVAlmacenCCDTO(Long cod) {
        setId(cod);
    }

    /**
     * mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public IVAlmacenCCDTO(Long cod, String name, String description) {
        setId(cod);
        setName(name);
        setDescription(description);
    }

    /**
     * @return the codArticulo
     */
    public final Long getCodArticulo() {
        return codArticulo;
    }

    /**
     * @param codArticulo
     *            the codArticulo to set
     */
    public final void setCodArticulo(Long codArticulo) {
        this.codArticulo = codArticulo;
    }

    public final IVAlmacenCCDTO setCodArticuloObject(Long codArticulo) {
        this.codArticulo = codArticulo;
        return this;
    }

}
