package es.gossan.gosbilling.abonado.cc.bean;

import java.util.Calendar;
import java.util.GregorianCalendar;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;

public final class AbonadoCCUtils {

    private AbonadoCCUtils() {

    }

    public static AbonadoServicioCCDTO createOptionalService(AbonadosCCDTO abonado, PaqueteServicioMKDTO service) {
        AbonadoServicioCCDTO abonadoServicio = new AbonadoServicioCCDTO();
        abonadoServicio.setAbonado(abonado);
        abonadoServicio.setServicio(service.getServicio());
        abonadoServicio.setFecHasta(null);
        GregorianCalendar firstDayMonth = new GregorianCalendar();
        firstDayMonth.set(Calendar.DAY_OF_MONTH, 1);
        abonadoServicio.setFecDesde(UtilsEnum.instance.limpiarFecha(firstDayMonth.getTime()));
        abonadoServicio.setIndFacturable(service.getIndFacturable());
        abonadoServicio.setNumCiclosFact(service.getNumCiclosFact());
        abonadoServicio.setNumCiclosAplicar(service.getNumCiclosAplicar());
        abonadoServicio.setImpPrecio(service.getImpPrecio());
        return abonadoServicio;
    }
}
