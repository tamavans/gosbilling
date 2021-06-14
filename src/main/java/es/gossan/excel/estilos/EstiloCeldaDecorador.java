package es.gossan.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

public abstract class EstiloCeldaDecorador implements IEstilo {

    /**
     * Atributo IEstilo que contiene el estilo anidado.
     */
    private IEstilo component;

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @return HSSFCell
     */
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        return celda;
    }

    /**
     * @return the component
     */
    public IEstilo getComponent() {
        return component;
    }

    /**
     * @param component
     *            the component to set
     */
    public void setComponent(IEstilo component) {
        this.component = component;
    }

}
