package es.gossan.gosbilling.cajas.co.business;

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
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.cajas.co.mapper.CajasCOMapper;

public class CajasCOBusiness extends AdapterBasicBusiness<CajasCODTO, CajasCOMapper> implements ICajasCOBusiness {
    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = 2056635177097886642L;

    private static final Logger logger = Logger.getLogger(CajasCOBusiness.class);

    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CajasCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_NOMBRE_OBL));
        }
        dto.setFecCreacion(new Date());
        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            dto.setTxtUsuarioAlta(user.getUsername());
        } else {
            dto.setTxtUsuarioAlta("Desconocido");
            logger.warn(this.getClass().toString() + " >>> beforeCreate: - Usuario desconocido -");
        }
    }

    @Override
    protected void afterCreate(CajasCODTO dto, CajasCODTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
        cabecera.setCaja(dto);
        cabecera.setImpInicial(0d);
        cabecerasCajaCOBusiness.create(cabecera);
        dto.setCabecera(cabecera);
    }

    @Override
    protected void beforeModify(CajasCODTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_NOMBRE_OBL));
        }
    }

    /*
     * Comprobamos si el la caja tiene operaciones abiertas obien ya tiene asignadas operaciones cerradas, en cualquiera de los casos expuestos
     * lanzamos un error de regla de negocio. (non-Javadoc)
     * 
     * @see es.gossan.core.business.AdapterBasicBusiness#beforeDelete(es.gossan.core.dto.BasicDTO)
     */
    @Override
    protected void beforeDelete(CajasCODTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        List<CajasUsuariosCODTO> clist = null;
        List<CabecerasCajaCODTO> list = null;
        // Long operaciones = null;
        CabecerasCajaCODTO filtro = null;
        CajasUsuariosCODTO filtroCaja = null;

        // // Validar operaciones en curso;
        // try {
        // // Valida si tiene operaciones asignadas la cabecera no cerrada.
        // operaciones = getDao().operacionesEnCurso(dto);
        // } catch (Exception e) {
        // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        // }
        // if (operaciones != null && operaciones.longValue() > 0) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_OPERACIONES));
        // }
        // operaciones = null; // liberamos la referencia

        filtro = new CabecerasCajaCODTO();
        filtro.setCaja(dto);
        // valida que las cabeceras abiertas no tengan operaciones y q no existan cabeceras cerradas.
        list = cabecerasCajaCOBusiness.obtenerCabecerasVacias(filtro);
        if (list == null || list.isEmpty()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_OPERACIONES));
        } else {
            for (CabecerasCajaCODTO item : list) {
                // Valida si tiene operaciones asignadas la cabecera no cerrada.
                if (item.getId() != null && item.getId().longValue() < 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_CO_VALIDA_ARQUEO));
                }
                for (CabecerasCajaCODTO ele : list) {
                    cabecerasCajaCOBusiness.delete(ele);
                }
            }
        }

        filtroCaja = new CajasUsuariosCODTO();
        filtroCaja.setCodCaja(dto.getId());
        clist = cajasUsuariosCOBusiness.find(filtroCaja);
        if (clist != null && !clist.isEmpty()) {
            // Borramos todas las cajas asociadas.
            for (CajasUsuariosCODTO item : clist) {
                cajasUsuariosCOBusiness.delete(item);
            }
        }
        clist = null;

    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean operacionesEnCurso(CajasCODTO dto) throws BusinessException {
        Long value = 0l;
        if (dto != null && dto.getId() != null) {
            try {
                value = getDao().operacionesEnCurso(dto);
                return value != null && value.longValue() > 0;
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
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
     * @return the cajasUsuariosCOBusiness
     */
    public ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

}