/**
 * 
 */
package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class AsociarServicioArticulo extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4728512484012559996L;

    /**
     * seleccion
     */
    private AbonadoArticuloCCDTO[] selecteds;
    private boolean mostrar;
    private List<AbonadoArticuloCCDTO> list;
    private CallBackAction cbaction;

    @Override
    public void init() {
        mostrar = false;
    }

    /**
     * abre el popup.
     */
    public void abrir(List<AbonadoArticuloCCDTO> listadoArticulos, List<String> listSelecteds) {
        mostrar = true;
        AbonadoArticuloCCDTO[] listado = null;
        int contador = 0;

        inicializar(listadoArticulos);

        if (listadoArticulos != null && !listadoArticulos.isEmpty() && listSelecteds != null && !listSelecteds.isEmpty()) {

            listado = new AbonadoArticuloCCDTO[listadoArticulos.size()];

            // recorremos por referencia todos los elemento hasta encontrar el seleccionados
            for (String referencia : listSelecteds) {
                for (AbonadoArticuloCCDTO item : listadoArticulos) {
                    if (StringUtils.equals(item.getRefArticulo(), referencia)) {
                        listado[contador] = item;
                        contador++;
                        break;
                    }
                }
            }
        }

        this.selecteds = listado;
    }

    public void guardar() {
        mostrar = false;
        if (cbaction != null) {
            cbaction.action();
        }
    }

    public void inicializar(List<AbonadoArticuloCCDTO> listadoArticulos) {
        list = new ArrayList<AbonadoArticuloCCDTO>();
        if (listadoArticulos != null && !listadoArticulos.isEmpty()) {
            for (AbonadoArticuloCCDTO item : listadoArticulos) {
                if (item.getFecDesinst() == null && !StringUtils.isBlank(item.getRefArticulo())) {
                    list.add(item);
                }
            }
        }
    }

    /**
     * @return the list
     */
    public List<AbonadoArticuloCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadoArticuloCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the selecteds
     */
    public AbonadoArticuloCCDTO[] getSelecteds() {
        return selecteds;
    }

    /**
     * @param selecteds
     *            the selecteds to set
     */
    public void setSelecteds(AbonadoArticuloCCDTO[] selecteds) {
        this.selecteds = selecteds;
    }

    /**
     * @return the mostrar
     */
    public boolean isMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
    }

    /**
     * @return the cbaction
     */
    public CallBackAction getCbaction() {
        return cbaction;
    }

    /**
     * @param cbaction
     *            the cbaction to set
     */
    public void setCbaction(CallBackAction cbaction) {
        this.cbaction = cbaction;
    }

}
