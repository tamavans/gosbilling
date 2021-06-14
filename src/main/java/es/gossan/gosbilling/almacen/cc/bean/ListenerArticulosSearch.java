package es.gossan.gosbilling.almacen.cc.bean;

import java.util.List;

import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;

public interface ListenerArticulosSearch {

    public void guardar(List<IVArticulosCCDTO> dir);

    public long getIDBean();
}
