package es.gossan.gosbilling.process.dto;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import jakarta.faces.model.SelectItem;

public class ProcesoFacturaDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5969258129079148383L;

    private List<SelectItem> operaciones;
    private String pid;
    private String maquina;
    private String valor;
    private boolean enabled;
    private String uid;

    public ProcesoFacturaDTO() {
        uid = UUID.randomUUID().toString();
    }

    /**
     * @return the operaciones
     */
    public List<SelectItem> getOperaciones() {
        return operaciones;
    }

    /**
     * @param operaciones
     *            the operaciones to set
     */
    public void setOperaciones(List<SelectItem> operaciones) {
        this.operaciones = operaciones;
    }

    /**
     * @return the pid
     */
    public String getPid() {
        return pid;
    }

    /**
     * @param pid
     *            the pid to set
     */
    public void setPid(String pid) {
        this.pid = pid;
    }

    /**
     * @return the maquina
     */
    public String getMaquina() {
        return maquina;
    }

    /**
     * @param maquina
     *            the maquina to set
     */
    public void setMaquina(String maquina) {
        this.maquina = maquina;
    }

    /**
     * @return the valor
     */
    public String getValor() {
        return valor;
    }

    /**
     * @param valor
     *            the valor to set
     */
    public void setValor(String valor) {
        this.valor = valor;
    }

    /**
     * @return the enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * @param enabled
     *            the enabled to set
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * @return the uid
     */
    public String getUid() {
        return uid;
    }

}
