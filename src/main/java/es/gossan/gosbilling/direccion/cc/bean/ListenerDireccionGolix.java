package es.gossan.gosbilling.direccion.cc.bean;

import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

public interface ListenerDireccionGolix {

    public void guardarDireccion(DireccionCCDTO dir, String idHogar);

    public long getIDBean();
}