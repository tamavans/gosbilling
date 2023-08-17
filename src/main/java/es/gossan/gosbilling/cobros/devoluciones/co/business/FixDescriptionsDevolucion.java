package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

public class FixDescriptionsDevolucion implements IDevolucionesBancarias {

    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        dto.setRefInterna(StringUtils.trim(dto.getRefInterna()));
        dto.setNumFactura(StringUtils.trim(dto.getNumFactura()));
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException {

        ErroresRecepcionCSBDTO error = null;
        List<IntroCarteraCODTO> elist = null;
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        try {
            intro.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));
            elist = introCarteraCOBusiness.find(intro);
        } catch (NumberFormatException ex) {
            elist = null;
        }

        // 1 Obtener el registro co intro cartera
        intro = null;
        if (elist != null && !elist.isEmpty()) {
            intro = elist.get(0);
        } else {
            if (!StringUtils.isBlank(dto.getNumFactura())) {
                intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(null);
                intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getId());
                intro.setMaxFecIntro(Boolean.TRUE);
                intro.setFactura(new FacturaBIDTO());
                // FACTURA NUM: 001062 FECHA: 01/02/20 14
                intro.getFactura().setNumFactura(dto.getNumFactura());
                elist = introCarteraCOBusiness.find(intro);
                intro = null;
                if (elist != null && !elist.isEmpty()) {
                    intro = elist.get(0);
                }
            }
        }

        if (intro != null) {
            intro.setTxtObsDesaplicado(dto.getContexto().getFileName());
            introCarteraCOBusiness.fixTxtObsDesaplicado(intro);
        } else {
            error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NO_ENCONTRADO));
        }

        return error;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

}
