package es.gossan.gosbilling.integration.alea.felix.dto;

public class WrapperFProductDTO<E> {
    private E data;
    private Boolean activeWifi;

    public WrapperFProductDTO() {
    }

    public WrapperFProductDTO(E data, boolean wifi) {
        this.data = data;
        this.activeWifi = wifi;
    }

    /**
     * @return the data
     */
    public E getData() {
        return data;
    }

    /**
     * @param data
     *            the data to set
     */
    public void setData(E data) {
        this.data = data;
    }

    /**
     * @return the activeWifi
     */
    public Boolean getActiveWifi() {
        return activeWifi;
    }

    /**
     * @param activeWifi
     *            the activeWifi to set
     */
    public void setActiveWifi(Boolean activeWifi) {
        this.activeWifi = activeWifi;
    }

}
