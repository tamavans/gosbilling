package es.gossan.gosbilling.abonado.cc.business;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.DateUtils;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;

public class AbonadoServicioCalcularFecha {

    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    public enum TipoDuaracion {
        MES(1), DIAS(0);

        private int value;

        private TipoDuaracion(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public Optional<Date> obtenerFecha(Date initDate, PaqueteServicioMKDTO identificadorServicio) throws BusinessException {

        List<PaqueteServicioMKDTO> listaServicio;
        try {
            listaServicio = paqueteServicioMKBusiness
                    .find(new PaqueteServicioMKDTO(identificadorServicio.getPaquete().getId(), identificadorServicio.getServicio().getId()));
        } catch (RuleException e) {
            throw new BusinessException(e.getMessage(), e);
        }

        if (listaServicio != null && !listaServicio.isEmpty()) {
            PaqueteServicioMKDTO servicioTipo = listaServicio.get(0);
            if (servicioTipo.getNumDurUnidades() != null && servicioTipo.getNumDurTipo() != null) {
                if (TipoDuaracion.MES.getValue() == servicioTipo.getNumDurUnidades()) {
                    return Optional.of(DateUtils.toDate(DateUtils.toLocalDate(initDate).plusMonths(servicioTipo.getNumDurUnidades())));
                } else {
                    return Optional.of(DateUtils.toDate(DateUtils.toLocalDate(initDate).plusDays(servicioTipo.getNumDurUnidades())));
                }
            }
        }

        return Optional.empty();
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

}
