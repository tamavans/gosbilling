package es.gossan.gosbilling.cobros.devoluciones.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;

public interface ILecturaDevolucionesFactoryMethod {

    ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException;
}
