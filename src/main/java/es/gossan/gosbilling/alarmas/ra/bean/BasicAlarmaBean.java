package es.gossan.gosbilling.alarmas.ra.bean;

import java.util.List;

import javax.faces.model.SelectItem;

import es.gossan.core.bean.BasicBean;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;

public class BasicAlarmaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5938949585518008605L;

    protected AlarmasRADTO dto = null;
    protected boolean editar = false;
    protected List<SelectItem> formasPago = null;
    protected boolean enableVolver = true;
    protected boolean valido = false; // indica si el dto es valido para persistirlo en bbdd.
    protected List<SelectItem> provision;

    private List<SelectItem> abonados;

    @Override
    public void init() {
    }

    /**
     * @return the dto
     */
    public AlarmasRADTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(AlarmasRADTO dto) {
        this.dto = dto;
    }

    /**
     * @return the editar
     */
    public boolean isEditar() {
        return editar;
    }

    /**
     * @param editar
     *            the editar to set
     */
    public void setEditar(boolean editar) {
        this.editar = editar;
    }

    /**
     * @return the formasPago
     */
    public List<SelectItem> getFormasPago() {
        return formasPago;
    }

    /**
     * @param formasPago
     *            the formasPago to set
     */
    public void setFormasPago(List<SelectItem> formasPago) {
        this.formasPago = formasPago;
    }

    /**
     * @return the enableVolver
     */
    public boolean isEnableVolver() {
        return enableVolver;
    }

    /**
     * @param enableVolver
     *            the enableVolver to set
     */
    public void setEnableVolver(boolean enableVolver) {
        this.enableVolver = enableVolver;
    }

    /**
     * @return the valido
     */
    public boolean isValido() {
        return valido;
    }

    /**
     * @param valido
     *            the valido to set
     */
    public void setValido(boolean valido) {
        this.valido = valido;
    }

    /**
     * @return the abonados
     */
    public List<SelectItem> getAbonados() {
        return abonados;
    }

    /**
     * @param abonados
     *            the abonados to set
     */
    public void setAbonados(List<SelectItem> abonados) {
        this.abonados = abonados;
    }

    /**
     * @return the provision
     */
    public List<SelectItem> getProvision() {
        return provision;
    }

    /**
     * @param provision
     *            the provision to set
     */
    public void setProvision(List<SelectItem> provision) {
        this.provision = provision;
    }
}
