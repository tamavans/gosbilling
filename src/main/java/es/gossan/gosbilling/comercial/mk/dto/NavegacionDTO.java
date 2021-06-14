package es.gossan.gosbilling.comercial.mk.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class NavegacionDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5425028326492398681L;

    private String pagina;
    private List<String> param;

    public NavegacionDTO() {
    }

    public NavegacionDTO(String pagina) {
        this.pagina = pagina;
    }

    public NavegacionDTO(String pagina, List<String> params) {
        this.pagina = pagina;
        this.param = params;
    }

    public void anadirParam(String dato) {
        if (!StringUtils.isBlank(dato)) {
            if (param == null) {
                param = new ArrayList<String>();
            }
            param.add(dato);
        }
    }

    /**
     * @return the pagina
     */
    public String getPagina() {
        return pagina;
    }

    /**
     * @param pagina
     *            the pagina to set
     */
    public void setPagina(String pagina) {
        this.pagina = pagina;
    }

    /**
     * @return the param
     */
    public List<String> getParam() {
        return param;
    }

    /**
     * @param param
     *            the param to set
     */
    public void setParam(List<String> param) {
        this.param = param;
    }

}
