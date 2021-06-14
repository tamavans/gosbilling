package es.gossan.gosbilling.callcenter.cl.bean;

import java.io.Serializable;

import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;

public class ViewPantalla implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1866370204077487640L;

    private PantallaCLDTO pantalla;
    private AccionCLDTO selected;

    public ViewPantalla() {
    }

    /**
     * @param selecteId
     *            the selecteId to set
     */
    public final void setSelectedId(Long selectedId) {
        selected = null;
        if (selectedId == null)
            return;
        if (pantalla != null && !pantalla.getAcciones().isEmpty()) {
            for (AccionCLDTO a : pantalla.getAcciones()) {
                if (a.getId().equals(selectedId)) {
                    selected = a;
                    break;
                }
            }
        }
    }

    /**
     * @return the selecteId
     */
    public final Long getSelectedId() {
        return selected != null ? selected.getId() : null;
    }

    /**
     * @return the pantalla
     */
    public final PantallaCLDTO getPantalla() {
        return pantalla;
    }

    /**
     * @param pantalla
     *            the pantalla to set
     */
    public final void setPantalla(PantallaCLDTO pantalla) {
        this.pantalla = pantalla;
    }

    /**
     * @return the selected
     */
    public final AccionCLDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(AccionCLDTO selected) {
        this.selected = selected;
    }

}