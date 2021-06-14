package es.gossan.excel.billing.request;

import java.util.List;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public class RequestBuscadorAbonado extends RequestExcel {

    private List<AbonadosCCDTO> list = null;

    private boolean imprimirArticulos = false;
    private boolean imprimirAtributos = false;

    /**
     * @return the list
     */
    public List<AbonadosCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadosCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the imprimirArticulos
     */
    public final boolean isImprimirArticulos() {
        return imprimirArticulos;
    }

    /**
     * @param imprimirArticulos
     *            the imprimirArticulos to set
     */
    public final void setImprimirArticulos(boolean imprimirArticulos) {
        this.imprimirArticulos = imprimirArticulos;
    }

    /**
     * @return the imprimirAtributos
     */
    public final boolean isImprimirAtributos() {
        return imprimirAtributos;
    }

    /**
     * @param imprimirAtributos
     *            the imprimirAtributos to set
     */
    public final void setImprimirAtributos(boolean imprimirAtributos) {
        this.imprimirAtributos = imprimirAtributos;
    }

}
