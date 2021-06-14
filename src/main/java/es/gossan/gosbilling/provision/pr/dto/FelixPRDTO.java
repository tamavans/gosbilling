package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public class FelixPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 1998182046480631075L;

    private String url;
    private String token;
    private Integer compartido;
    private String perfil;
    private Integer indDefecto;

    private transient DireccionCCDTO direccion;

    public FelixPRDTO() {
    }

    public FelixPRDTO(Long id) {
        this.setId(id);
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getCompartido() {
        return compartido;
    }

    public void setCompartido(Integer compartido) {
        this.compartido = compartido;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public Integer getIndDefecto() {
        return indDefecto;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public void setIndDefecto(Integer indDefecto) {
        this.indDefecto = indDefecto;
    }
}
