package es.gossan.gosbilling.query.ge.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class QueryInfoDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4041846281820792064L;

    private int error = 0; // 1 si hay error
    private String msg = ""; // mensaje de error o query mensaje de registros modificados en caso de query insert, update, delete.
    private List<Map<String, Object>> datos; // datos de la query si es una select y la ejecución fue correcta

    public QueryInfoDTO() {
        error = 0;
        msg = "";
        datos = null;
    }

    /**
     * @return the error
     */
    public int getError() {
        return error;
    }

    /**
     * @param error
     *            the error to set
     */
    public void setError(int error) {
        this.error = error;
    }

    /**
     * @return the msg
     */
    public String getMsg() {
        return msg;
    }

    /**
     * @param msg
     *            the msg to set
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * @return the datos
     */
    public List<Map<String, Object>> getDatos() {
        return datos;
    }

    /**
     * @param datos
     *            the datos to set
     */
    public void setDatos(List<Map<String, Object>> datos) {
        this.datos = datos;
    }

}
