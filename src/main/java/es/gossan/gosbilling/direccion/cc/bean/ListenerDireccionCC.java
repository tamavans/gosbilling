package es.gossan.gosbilling.direccion.cc.bean;

import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public interface ListenerDireccionCC {

    public void guardarDireccion(DireccionCCDTO dir);

    public long getIDBean();
}
