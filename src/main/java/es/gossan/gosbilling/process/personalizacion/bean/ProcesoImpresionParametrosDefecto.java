package es.gossan.gosbilling.process.personalizacion.bean;

import java.util.Locale;
import java.util.Map;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

public class ProcesoImpresionParametrosDefecto implements IProcesoImpresionParametros {

    @Override
    public void init() {
        // Inicializacion
    }

    @Override
    public void update(Locale locale, FacturaBIDTO f, Map<String, String> map) throws BusinessException, RuleException {
        // Extraer gestion comun de parametros para impresion de facturas
    }
}
