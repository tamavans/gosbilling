package es.gossan.excel.billing.request;

import java.util.List;

import es.gossan.excel.RequestExcel;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public class RequestBuscadorCliente extends RequestExcel {

    private List<ClienteCCDTO> list = null;

    private boolean imprimirAtributos = false;

    private boolean imprimePaquete = false;

    /**
     * @return the list
     */
    public List<ClienteCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ClienteCCDTO> list) {
        this.list = list;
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

    public boolean isImprimePaquete() {
        return imprimePaquete;
    }

    public void setImprimePaquete(boolean imprimePaquete) {
        this.imprimePaquete = imprimePaquete;
    }

}
