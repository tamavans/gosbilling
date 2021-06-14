package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class IPTVPRDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2172711671005511872L;

    private Long codServicio;
    private String codIPTV;

    public IPTVPRDTO() {
    }

    public IPTVPRDTO(Long codServicio) {
        this.codServicio = codServicio;
    }

    /**
     * @return the codIPTV
     */
    public final String getCodIPTV() {
        return codIPTV;
    }

    /**
     * @param codIPTV
     *            the codIPTV to set
     */
    public final void setCodIPTV(String codIPTV) {
        this.codIPTV = codIPTV;
    }

    /**
     * @return the codServicio
     */
    public final Long getCodServicio() {
        return codServicio;
    }

    /**
     * @param codServicio
     *            the codServicio to set
     */
    public final void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

}