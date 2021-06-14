package es.gossan.gosbilling.integracion.aeat.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.it.aeat.sii.v1_1.ClaveTipoComunicacionType;
import es.gossan.it.aeat.sii.v1_1.SuministroLRFacturasEmitidas;

public interface IAEATGenerarSII {

    SuministroLRFacturasEmitidas generar(ClaveTipoComunicacionType tipoComunicacion, EmpresaBIDTO empresa, int idFicheroSii,
            List<FacturaBIDTO> facturas) throws BusinessException;
}
