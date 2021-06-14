package es.gossan.core.jsf.utils;

public class WrapperDTO<E, K> {
    private E dto;
    private K value;

    public WrapperDTO() {
    }

    public WrapperDTO(E dto, K value) {
        this.dto = dto;
        this.value = value;
    }

    /**
     * @return the dto
     */
    public E getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(E dto) {
        this.dto = dto;
    }

    /**
     * @return the value
     */
    public K getValue() {
        return value;
    }

    /**
     * @param value
     *            the value to set
     */
    public void setValue(K value) {
        this.value = value;
    }

}
