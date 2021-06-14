package es.gossan.gosbilling.cobros.co.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.devoluciones.co.business.IDevolucionesBancariasBussines;
import es.gossan.gosbilling.cobros.devoluciones.co.business.ILecturaDevolucionesFactoryMethod;
import es.gossan.gosbilling.cobros.devoluciones.co.business.ILecturaDevolucionesTemplate;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LecturaDevolucionesFactoryMethodImpl.TipoFicheroDevolucion;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public class ProcessDevolucionesBancariasBusiness implements IProcessDevolucionesBancariasBusiness {

    private static final Logger logger = Logger.getLogger(ProcessDevolucionesBancariasBusiness.class);
    private ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod;
    private IDevolucionesBancariasBussines devolucionesBancariasBusiness;

    public List<ErroresRecepcionCSBDTO> loadFromFile(GenCSBSEPADTO dto) throws RuleException, BusinessException {
        List<ErroresRecepcionCSBDTO> errores = new ArrayList<>();
        ErroresRecepcionCSBDTO err = null;
        TipoFicheroDevolucion tipoFichero = null;

        tipoFichero = selecctFileType(dto);
        ILecturaDevolucionesTemplate lecturaDevolucionesTemplate = lecturaDevolucionesFactoryMethod.crearLector(tipoFichero);

        List<DevolucionDTO> devoluciones = lecturaDevolucionesTemplate.leerDevoluciones(dto);
        if (devoluciones != null && !devoluciones.isEmpty()) {
            for (DevolucionDTO d : devoluciones) {
                devolucionesBancariasBusiness.comprobarRequisitos(d);
            }
            for (DevolucionDTO d : devoluciones) {
                try {
                    err = devolucionesBancariasBusiness.aplicarDevolucion(d);
                    if (err != null)
                        errores.add(err);
                } catch (RuleException ex) {
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(ex.getMessage());
                    errores.add(err);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
                    errores.add(err);
                }
            }
        } else {
            err = new ErroresRecepcionCSBDTO();
            err.setCodigo("Fichero");
            err.setNombre(dto.getFileName());
            err.setDetalleError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_VACIO, tipoFichero.name()));
            errores.add(err);
        }

        return errores;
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
