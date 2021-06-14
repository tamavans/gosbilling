package es.gossan.gosbilling.google.api;

import java.io.Serializable;

import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;

public interface IGoogleCalendarFacade extends Serializable {

    void addEvent(IncidenciasPasosSPDTO dto);

    void removeEvent(IncidenciasPasosSPDTO dto);
}
