package es.gossan.gosbilling.param.re.dto;

import java.util.Date;

public class BKInformesREDTO extends InformesREDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1590798860442987461L;

    private String username;
    private Date fechOperacion;

    /**
     * Constructor xdefecto
     */
    public BKInformesREDTO() {
    }

    /**
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username
     *            the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return the fechOperacion
     */
    public Date getFechOperacion() {
        return fechOperacion;
    }

    /**
     * @param fechOperacion
     *            the fechOperacion to set
     */
    public void setFechOperacion(Date fechOperacion) {
        this.fechOperacion = fechOperacion;
    }

}
