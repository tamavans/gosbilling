package es.gossan.gosbilling.servicios.usuario.dto;

import es.gossan.core.dto.BasicDTO;

public class UsuarioUSDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4667702712724683467L;
    // name --> padre basic dto
    private String passwd;

    public UsuarioUSDTO() {
    }

    public UsuarioUSDTO(String name, String passwd) {
        super.setName(name);
        this.passwd = passwd;
    }

    /**
     * @return the passwd
     */
    public final String getPasswd() {
        return passwd;
    }

    /**
     * @param passwd
     *            the passwd to set
     */
    public final void setPasswd(String passwd) {
        this.passwd = passwd;
    }

}
