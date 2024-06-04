package es.gossan.gosbilling.cajas.co.business;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.cajas.co.mapper.OperacionesCajaCOMapper;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class OperacionesCajaCOBusiness extends AdapterBasicBusiness<OperacionesCajaCODTO, OperacionesCajaCOMapper>
        implements IOperacionesCajaCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 6107167487812154183L;

    private Logger logger = Logger.getLogger(OperacionesCajaCOBusiness.class);

    private IConceptosCajaCOBusiness conceptosCajaCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(OperacionesCajaCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getConcepto() == null || (dto.getConcepto().getId() == null && StringUtils.isBlank(dto.getConcepto().getName()))) {
            // El concepto es obligatorio
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_CONCEPTOS));
        }

        if (dto.getCabecera() == null || dto.getCabecera().getId() == null) {
            // Es obligatorio indicar la caja
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_CABECERA));
        }

        if (dto.getIndOperacion() == null) {
            // Es obligatorio indicar el tipo de operacion (cargo o abono)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_TIPO_OPERACION));
        }

        if (dto.getImpOperacion() == null) {
            // Es obligatorio indicar el importe de la operacion
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VAL_IMPORTE));
        }

        if (dto.getImpOperacion().doubleValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_IMPORTE_POSTIVO));
        }

        if (dto.getImpOperacion().doubleValue() > 9999999999d) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_IMPORTE_MAXIMO));
        }
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("Desconocido");
            logger.warn(this.getClass().toString() + " >>> beforeCreate: - Usuario desconocido -");
        }

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAJA_MODO_CIERRE);
        if (param != null && !StringUtils.isBlank(param.getValor()) && param.getValor().trim().equals("1")) {
            CabecerasCajaCODTO cabecera = null;
            cabecera = cabecerasCajaCOBusiness.findById(dto.getCabecera());
            if (cabecera.getFecCierre() == null
                    && UtilsEnum.instance.limpiarFecha(cabecera.getFecApertura()).before(UtilsEnum.instance.limpiarFecha(new Date()))) {
                SimpleDateFormat sdf = new SimpleDateFormat(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                        FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VALIDACION_CIERRE_DIARIO, sdf.format(cabecera.getFecApertura())));
            }
        }

        dto.setFecOperacion(new Date());

        if (dto.getConcepto().getId() == null) {
            conceptosCajaCOBusiness.create(dto.getConcepto());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public double calcularTotalEnCaja(OperacionesCajaCODTO dto) throws BusinessException {
        double total = 0.0;
        List<OperacionesCajaCODTO> list;
        IntroCarteraCODTO filtroIntro = null;
        List<IntroCarteraCODTO> ilist = null;

        if (dto == null || dto.getCabecera() == null || dto.getCabecera().getId() == null || dto.getCabecera().getCaja() == null
                || dto.getCabecera().getCaja().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta parametros");
        }

        try {
            CabecerasCajaCODTO cabecera = cabecerasCajaCOBusiness.findById(dto.getCabecera());
            if (cabecera.getImpInicial() != null) {
                total = cabecera.getImpInicial().doubleValue();
            }
            cabecera = null;
            list = super.doFind(dto);
            if (list != null && !list.isEmpty()) {
                for (OperacionesCajaCODTO item : list) {
                    if (item.getImpOperacion() != null && item.getImpOperacion().doubleValue() > 0) {
                        if (item.getIndOperacion() != null && item.getIndOperacion().intValue() == 1) {
                            total += item.getImpOperacion().doubleValue();
                        } else {
                            total -= item.getImpOperacion().doubleValue();
                        }
                    }
                }
            }
            list = null;

            filtroIntro = new IntroCarteraCODTO();
            filtroIntro.setCodCabeceraCaja(dto.getCabecera().getId());
            ilist = introCarteraCOBusiness.find(filtroIntro);
            if (ilist != null && !ilist.isEmpty()) {
                for (IntroCarteraCODTO item : ilist) {
                    total += ((item.getImpHaber() != null) ? item.getImpHaber().doubleValue() : 0d)
                            - (item.getImpDebe() != null ? item.getImpDebe().doubleValue() : 0d);
                }
            }
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return total;
    }

    /**
     * @return the conceptosCajaCOBusiness
     */
    public IConceptosCajaCOBusiness getConceptosCajaCOBusiness() {
        return conceptosCajaCOBusiness;
    }

    /**
     * @param conceptosCajaCOBusiness
     *            the conceptosCajaCOBusiness to set
     */
    public void setConceptosCajaCOBusiness(IConceptosCajaCOBusiness conceptosCajaCOBusiness) {
        this.conceptosCajaCOBusiness = conceptosCajaCOBusiness;
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the cabecerasCajaCOBusiness
     */
    public ICabecerasCajaCOBusiness getCabecerasCajaCOBusiness() {
        return cabecerasCajaCOBusiness;
    }

    /**
     * @param cabecerasCajaCOBusiness
     *            the cabecerasCajaCOBusiness to set
     */
    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}