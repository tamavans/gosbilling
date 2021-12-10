package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class LecturaDevolucionesFactoryMethodImpl implements ILecturaDevolucionesFactoryMethod {

    private static final Logger logger = Logger.getLogger(LecturaDevolucionesFactoryMethodImpl.class);

    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IParamGSBusiness paramGSBusiness;

    public static enum TipoFicheroDevolucion {
        SEPA_XML, SEPA_X9D, SEPA_TXT, N19;

        public static TipoFicheroDevolucion fromValue(Integer tipo) {
            if (tipo != null)
                for (TipoFicheroDevolucion t : TipoFicheroDevolucion.values()) {
                    if (t.ordinal() == tipo.intValue())
                        return t;
                }
            return null;
        }
    }

    @Override
    public ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException {
        ILecturaDevolucionesTemplate lector = null;

        if (tipo == null)
            tipo = TipoFicheroDevolucion.SEPA_XML;

        switch (tipo) {
            case SEPA_XML:
                lector = crearLecturaSEPAXML();
                break;
            case SEPA_X9D:
                lector = crearLecturaSEPAX9D();
                break;
            case SEPA_TXT:
                lector = new LecturaSEPATextoTemplate();
                break;
            case N19:
                lector = new LecturaN19TextoDevolucionesTemplate();
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Fichero desconocido");
        }
        return lector;
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAXML() throws BusinessException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPATemplate(tokensNFactura, getPrefixRemesa());
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAX9D() throws BusinessException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPAX9DTemplate(tokensNFactura, getPrefixRemesa());
    }

    private String getPrefixRemesa() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PREFIJO_REMESA_SEPA);
            if (param != null && StringUtils.isNotBlank(param.getValor()))
                return param.getValor() + "_";
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    private List<WrapperDTO<String, String>> recuperarNFacturaTemplates() throws BusinessException {
        List<WrapperDTO<String, String>> tokensNFactura = new ArrayList<>();
        FormaPagoCODTO filtro = new FormaPagoCODTO();
        filtro.setFiltroN19(Boolean.TRUE);
        List<FormaPagoCODTO> listFPago = null;
        try {
            listFPago = formaPagoCOBusiness.find(filtro);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
        }

        if (listFPago != null && !listFPago.isEmpty()) {
            String[] aux;
            for (FormaPagoCODTO e : listFPago) {
                if (!StringUtils.isBlank(e.getTxtDescripcionDefecto())) {
                    aux = e.getTxtDescripcionDefecto().split("%NUMFACTURA%");
                    if (aux.length > 1) {
                        tokensNFactura.add(new WrapperDTO<String, String>(aux[0], StringUtils.substringBetween(aux[1], "", "%")));
                    }
                }
            }
        }
        listFPago = null;
        return tokensNFactura;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
