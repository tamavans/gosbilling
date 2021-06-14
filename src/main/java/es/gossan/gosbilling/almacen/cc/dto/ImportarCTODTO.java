package es.gossan.gosbilling.almacen.cc.dto;

public class ImportarCTODTO extends IVCTOCCDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6984831588784135742L;
    private int error = 0;
    private String msg = null;

    public ImportarCTODTO() {
    }

    public int getError() {
        return error;
    }

    public void setError(int error) {
        this.error = error;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

}
