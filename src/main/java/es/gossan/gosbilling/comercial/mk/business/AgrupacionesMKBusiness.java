package es.gossan.gosbilling.comercial.mk.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesMKMapper;

/**
 * Implementación de negocio.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class AgrupacionesMKBusiness extends AdapterBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> implements IAgrupacionesMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2120258194935095899L;

    private IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_AGRUPACION_NAME_OBL));
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            dto.setIndTipoRef("S");
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException {
        List<AgrupacionesMKDTO> res = null;

        if (dto != null && dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            try {
                res = getDao().obtenerAgrupacionesPaquete(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se han informado los parametros obligatorios");
        }
        return res;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        List<AgrupacionesMKDTO> list = null;
        try {
            list = getDao().obtenerOfertas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
            }

            // Almacenamos para cada sercicio los cuadrantes de descuentos asociados en la agrupación
            Map<Long, List<CuadrantesDescuentoMKDTO>> cuadrantesDescuentosPorServicios = new HashMap<>();

            List<AgrupacionesMKDTO> agrupacionesList = getDao().obtenerOfertas(dto);

            if (agrupacionesList != null) {

                for (AgrupacionesMKDTO agrupacionLoop : agrupacionesList) {

                    for (AgrupacionesDescuentosMKDTO agrupacionDescuentoLoop : agrupacionLoop.getDescuentos()) {

                        if (agrupacionDescuentoLoop.getCuadrante() != null && agrupacionDescuentoLoop.getCuadrante().getServicio() != null
                                && agrupacionDescuentoLoop.getCuadrante().getServicio().getId() != null) {

                            if (cuadrantesDescuentosPorServicios.containsKey(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())) {
                                cuadrantesDescuentosPorServicios.get(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())
                                        .add(agrupacionDescuentoLoop.getCuadrante());
                            } else {
                                cuadrantesDescuentosPorServicios.put(agrupacionDescuentoLoop.getCuadrante().getServicio().getId(),
                                        new ArrayList<>(Arrays.asList(agrupacionDescuentoLoop.getCuadrante())));
                            }
                        }
                    }
                }
            }

            return cuadrantesDescuentosPorServicios;
        } catch (SQLException | GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void afterCreate(AgrupacionesMKDTO dto, AgrupacionesMKDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        try {
            if (dto.getDescuentos() == null || !dto.getDescuentos().isEmpty()) {
                for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                    if (item.getCodSec() == null) {
                        item.setAgrupacion(dto);
                        agrupacionesDescuentosMKBusiness.create(item);
                    }
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException re) {
            dto.setId(null);
            throw re;
        }
    }

    /**
     * Modifica la agrupación y actualiza las vinculaciones con los cuadrantes.
     * 
     * @param dto
     * @param eliminar
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void aplicarModificaciones(AgrupacionesMKDTO dto, List<AgrupacionesDescuentosMKDTO> eliminar) throws BusinessException, RuleException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        if (StringUtils.isBlank(dto.getName())) {
            // el nombre es obligatorio
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_AGRUPACION_NAME_OBL));
        }
        try {
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (eliminar != null && !eliminar.isEmpty()) {
            AgrupacionesDescuentosMKDTO agrdes = new AgrupacionesDescuentosMKDTO();
            agrdes.setAgrupacion(dto);
            agrdes.setCuadranteSelected(new ArrayList<Long>());
            for (AgrupacionesDescuentosMKDTO item : eliminar) {
                agrdes.getCuadranteSelected().add(item.getCuadrante().getId());
            }
            agrupacionesDescuentosMKBusiness.desvincularCuadrantes(agrdes);
        }

        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                item.setAgrupacion(dto);
                agrupacionesDescuentosMKBusiness.persistirRelacion(item);
            }
        }
    }

    /**
     * @return the agrupacionesDescuentosMKBusiness
     */
    public IAgrupacionesDescuentosMKBusiness getAgrupacionesDescuentosMKBusiness() {
        return agrupacionesDescuentosMKBusiness;
    }

    /**
     * @param agrupacionesDescuentosMKBusiness
     *            the agrupacionesDescuentosMKBusiness to set
     */
    public void setAgrupacionesDescuentosMKBusiness(IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness) {
        this.agrupacionesDescuentosMKBusiness = agrupacionesDescuentosMKBusiness;
    }
}