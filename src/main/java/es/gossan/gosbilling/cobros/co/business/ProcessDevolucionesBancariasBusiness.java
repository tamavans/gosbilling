package es.gossan.gosbilling.cobros.co.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.business.IDevolucionesBancariasBussines;
import es.gossan.gosbilling.cobros.devoluciones.co.business.ILecturaDevolucionesFactoryMethod;
import es.gossan.gosbilling.cobros.devoluciones.co.business.ILecturaDevolucionesTemplate;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public class ProcessDevolucionesBancariasBusiness implements IProcessDevolucionesBancariasBusiness {

    private ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod;
    private IDevolucionesBancariasBussines devolucionesBancariasBusiness;

    @Override
    public List<DevolucionDTO> leerDevoucionesDesdeArchivo(GenCSBSEPADTO dto) throws BusinessException, RuleException {

        TipoFicheroDevolucion tipoFichero = null;
        List<DevolucionDTO> devoluciones = new ArrayList<>();

        tipoFichero = selecctFileType(dto);
        ILecturaDevolucionesTemplate lecturaDevolucionesTemplate = lecturaDevolucionesFactoryMethod.crearLector(tipoFichero);

        devoluciones = lecturaDevolucionesTemplate.leerDevoluciones(dto);
        return devoluciones;
    }

    @Override
    public ErroresRecepcionCSBDTO procesarDevolucion(DevolucionDTO devolucion) throws RuleException, BusinessException {
        devolucionesBancariasBusiness.comprobarRequisitos(devolucion);
        return devolucionesBancariasBusiness.aplicarDevolucion(devolucion);
    }

    private TipoFicheroDevolucion selecctFileType(GenCSBSEPADTO dto) {
        TipoFicheroDevolucion tipoFichero = null;
        if (dto.getTipoFichero() == null || TipoFicheroDevolucion.SEPA_XML.equals(TipoFicheroDevolucion.fromValue(dto.getTipoFichero()))) {
            if (StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9D") || StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9R")) {
                tipoFichero = TipoFicheroDevolucion.SEPA_X9D;
            } else {
                tipoFichero = TipoFicheroDevolucion.SEPA_XML;
            }
        } else {
            tipoFichero = TipoFicheroDevolucion.fromValue(dto.getTipoFichero());
        }
        return tipoFichero;
    }

    public void setLecturaDevolucionesFactoryMethod(ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod) {
        this.lecturaDevolucionesFactoryMethod = lecturaDevolucionesFactoryMethod;
    }

    public void setDevolucionesBancariasBusiness(IDevolucionesBancariasBussines devolucionesBancariasBusiness) {
        this.devolucionesBancariasBusiness = devolucionesBancariasBusiness;
    }

}
