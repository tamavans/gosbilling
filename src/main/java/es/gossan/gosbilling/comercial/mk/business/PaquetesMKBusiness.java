package es.gossan.gosbilling.comercial.mk.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteDominioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteGRPImpresionMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteIncidenciaMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaquetesMKMapper;

public class PaquetesMKBusiness extends AdapterBasicBusiness<PaquetesMKDTO, PaquetesMKMapper> implements IPaquetesMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -8213567965398688242L;

    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness;
    private IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness;
    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    private IPaqueteDominioMKBusiness paqueteDominioMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void afterCreate(PaquetesMKDTO dto, PaquetesMKDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (PaqueteServicioMKDTO item : dto.getServicios()) {
                item.setPaquete(created);
                paqueteServicioMKBusiness.create(item);
            }
        }

        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(created.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(created);
                paqueteDominioMKDTO.setDominio(item.getId());
                paqueteDominioMKBusiness.create(paqueteDominioMKDTO);
            }
        }
    }

    @Override
    protected void beforeModify(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        if (dto.getIndMostrar() == null) {
            dto.setIndMostrar(0);
        }
        dto.setName(StringUtils.trim(dto.getName()));
    }

    @Override
    protected void afterModify(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        paqueteGRPImpresionMKBusiness.deleteByPackage(new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId()));
        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }
    }

    @Override
    protected void beforeDelete(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        if (dto.getId() == null || dto.getId().longValue() < 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            Long value = getDao().comprobarPaqueteEnUso(dto);
            if (value != null && value.longValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PAQUETE_MK_VAL_ELIMINAR,
                        dto.getName(), String.valueOf(value)));
            }
        } catch (SQLException sqle) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sqle);
        } catch (GossanMapperException gosex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gosex);
        }

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;
            Boolean paqueteEnDominio = false;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(dto);
                paqueteDominioMKDTO.setDominio(item.getId());
                if (!paqueteDominioMKBusiness.find(paqueteDominioMKDTO).isEmpty()) {
                    paqueteEnDominio = true;
                    break;
                }
            }

            if (!paqueteEnDominio) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
            }
        }

        PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
        filtroServ.setPaquete(dto);
        paqueteServicioMKBusiness.borrarPorPaquete(filtroServ);

        PaqueteAgrupacionesMKDTO filtroAgrupacion = new PaqueteAgrupacionesMKDTO();
        filtroAgrupacion.setPaquete(dto);
        paqueteAgrupacionesMKBusiness.borrarPorPaquete(filtroAgrupacion);

        paqueteIncidenciaMKBusiness.delete(new PaqueteIncidenciaMKDTO().setIdObject(dto.getId()));

        PaqueteDominioMKDTO paqueteDominioMKDTO = new PaqueteDominioMKDTO();
        paqueteDominioMKDTO.setPaquete(dto);
        paqueteDominioMKBusiness.delete(paqueteDominioMKDTO);
    }

    @Override
    public List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAgrupacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerPaquetes4Agrupacion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected PaquetesMKDTO beforeFind(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.beforeFind(dto);

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }

        return dto;
    }

    @Override
    public List<PaquetesMKDTO> findAll(PaquetesMKDTO dto) throws BusinessException, RuleException {
        PaquetesMKDTO vDto = new PaquetesMKDTO();

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            vDto.setListadoDominio(user.getDominios());
        }
        return super.find(vDto); // Utilizamos el find para poder filtrar por el dominio
    }

    @Override
    protected void beforeFindById(PaquetesMKDTO dto) throws RuleException, BusinessException {
        super.beforeFindById(dto);

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }
    }

    private void validate(PaquetesMKDTO dto) throws BusinessException {
        if (StringUtils.isBlank(dto.getName()))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name"));

        if (dto.getFecDesde() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));

        if (dto.getProducto() == null || dto.getProducto().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto"));

        if (dto.getIndMostrar() == null) {
            dto.setIndMostrar(1);
        }

        if (dto.getIndTelefonia() == null) {
            dto.setBoolTelefonia(false);
        }

        if (dto.getTasaAutodeclaracion() == null) {
            dto.setBoolTasaAutodeclaracion(false);
        }

        dto.setName(StringUtils.trim(dto.getName()));
    }

    /**
     * @return the paqueteServicioMKBusiness
     */
    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    /**
     * @param paqueteServicioMKBusiness
     *            the paqueteServicioMKBusiness to set
     */
    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    /**
     * @return the paqueteAgrupacionesMKBusiness
     */
    public IPaqueteAgrupacionesMKBusiness getPaqueteAgrupacionesMKBusiness() {
        return paqueteAgrupacionesMKBusiness;
    }

    /**
     * @param paqueteAgrupacionesMKBusiness
     *            the paqueteAgrupacionesMKBusiness to set
     */
    public void setPaqueteAgrupacionesMKBusiness(IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness) {
        this.paqueteAgrupacionesMKBusiness = paqueteAgrupacionesMKBusiness;
    }

    /**
     * @return the paqueteGRPImpresionMKBusiness
     */
    public final IPaqueteGRPImpresionMKBusiness getPaqueteGRPImpresionMKBusiness() {
        return paqueteGRPImpresionMKBusiness;
    }

    /**
     * @param paqueteGRPImpresionMKBusiness
     *            the paqueteGRPImpresionMKBusiness to set
     */
    public final void setPaqueteGRPImpresionMKBusiness(IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness) {
        this.paqueteGRPImpresionMKBusiness = paqueteGRPImpresionMKBusiness;
    }

    public IPaqueteIncidenciaMKBusiness getPaqueteIncidenciaMKBusiness() {
        return paqueteIncidenciaMKBusiness;
    }

    public void setPaqueteIncidenciaMKBusiness(IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness) {
        this.paqueteIncidenciaMKBusiness = paqueteIncidenciaMKBusiness;
    }

    public IPaqueteDominioMKBusiness getPaqueteDominioMKBusiness() {
        return paqueteDominioMKBusiness;
    }

    public void setPaqueteDominioMKBusiness(IPaqueteDominioMKBusiness paqueteDominioMKBusiness) {
        this.paqueteDominioMKBusiness = paqueteDominioMKBusiness;
    }

}