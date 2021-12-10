package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LectorSEPAXML.LectorSEPAXMLBuilder;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public class LecturaSEPATemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = Logger.getLogger(LecturaSEPATemplate.class);

    private List<WrapperDTO<String, String>> tokensNFactura = null;
    private String prefixCodRemesa = null;

    public LecturaSEPATemplate(List<WrapperDTO<String, String>> tokensNFactura, String prefixCodRemesa) {
        this.tokensNFactura = tokensNFactura;
        this.prefixCodRemesa = prefixCodRemesa;
    }

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        List<DevolucionDTO> devoluciones = null;

        // tokens para buscar

        try {
            devoluciones = new LectorSEPAXMLBuilder().fechaDevolucion(dto.getFechaDevolucion()).fileName(dto.getFileName()).xmlStream(dto.getIs())
                    .tokensNFactura(tokensNFactura)

                    .prefixCodRemesa(prefixCodRemesa)

                    .validateCodRemesa(Boolean.TRUE.equals(dto.getValidarCodigoRemesa()))

                    .validateRefereciaSEPA(Boolean.TRUE.equals(dto.getValidarReferenciaSEPA()))

                    .build().leerDevoluciones();

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_LECTURA));
        }
        return devoluciones;
    }

}
