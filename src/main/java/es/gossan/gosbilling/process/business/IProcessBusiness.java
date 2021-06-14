package es.gossan.gosbilling.process.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.process.dto.ProcessDTO;

public interface IProcessBusiness {

    /**
     * Los parametros se vuelcan en el mismo orden que están contenidos en data.
     * 
     * Paramtros q debe contener datos: sCodCliente, sCodCliente_P, sCodPeriodo, sCodCiclo, sFechaDesde, sFechaHasta, sIndAlta, sIndActuacion,
     * sIndFormaPago, sNumFormaPago, sIndFiscal, sNombre, sApellido, sLastApellido, sCalle, sCP, sCodProvincia, sCodLocalidad, sCodPais, sCatImp,
     * sIndImpresion, sIndFacturable, sDiasVenc, sCDescuento, sCodCatCliente, sCodGrpImpresion, sCodTipCliente, sTipoFactura, sNumEjecucion,
     * sFechaEmision, sFechaVencimiento, sNumFactInterno, sIndSimulacion, sNumFactura
     * 
     * @param processDTO
     * @return Devuelve -1 en caso de error.
     * @throws BusinessException
     */
    long enviarFacturas(ProcessDTO processDTO) throws BusinessException;
}
