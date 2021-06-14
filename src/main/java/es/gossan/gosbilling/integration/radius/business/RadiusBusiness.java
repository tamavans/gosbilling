package es.gossan.gosbilling.integration.radius.business;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integration.radius.dao.IRadiusDAO;
import es.gossan.gosbilling.integration.radius.dao.RadiusDAO;
import es.gossan.gosbilling.integration.radius.dao.RadiusGeneralDAO;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class RadiusBusiness implements IRadiusBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 3060947468840168350L;

    private IParamGSBusiness paramGSBusiness;

    @Override
    public RadiusDTO create(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;

        if (StringUtils.isBlank(dto.getUsername())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER_OBL));
        }

        if (StringUtils.isBlank(dto.getPasswd())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_PASS_OBL));
        }

        if (StringUtils.isBlank(dto.getGroupId())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_GRUPO_OBL));
        }

        if (StringUtils.isBlank(dto.getServiceId())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_SERVICIO_OBL));
        }

        if (StringUtils.isBlank(dto.getFirstname())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_NOMBRE_OBL));
        }

        if (StringUtils.isBlank(dto.getLastname())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_APELLIDOS_OBL));
        }

        if (StringUtils.isBlank(dto.getPhone())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_TELEFONO_OBL));
        }

        if (StringUtils.isBlank(dto.getCity())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_LOCALIDAD_OBL));
        }

        if (StringUtils.isBlank(dto.getZip())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_CODIGOPOSTAL_OBL));
        }

        if (StringUtils.isBlank(dto.getAddress())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_DIRECCION_OBL));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());

                if (dao.existeUsuario(dto) > 0) {
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER, dto.getUsername()));
                }

                dao.save(dto);

            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
        return dto;
    }

    @Override
    public void delete(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                dao.delete(dto);
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
    }

    @Override
    public Boolean existe(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;
        Boolean existe = Boolean.FALSE;

        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER_OBL));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                existe = dao.existeUsuario(dto) > 0;
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
        return existe;
    }

    @Override
    public Boolean isEnable(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;
        Boolean existe = Boolean.FALSE;

        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER_OBL));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                existe = dao.isEnable(dto) > 0;
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
        return existe;
    }

    @Override
    public void enable(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;

        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER_OBL));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                dao.enable(dto);
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
    }

    @Override
    public void disable(RadiusDTO dto) throws BusinessException, RuleException {
        ParamGSDTO param = null;

        if (dto == null || StringUtils.isBlank(dto.getUsername())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_RADIUS_VAL_USER_OBL));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                dao.disable(dto);
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
    }

    @Override
    public List<RadiusServiceDTO> services() throws BusinessException, RuleException {
        ParamGSDTO param = null;
        List<RadiusServiceDTO> listService = new ArrayList<>();
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                listService = dao.services();
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
        return listService;
    }

    @Override
    public List<RadiusUserGroupDTO> userGroups() throws BusinessException, RuleException {
        ParamGSDTO param = null;
        List<RadiusUserGroupDTO> listService = new ArrayList<>();
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            IRadiusDAO dao = null;
            try {
                dao = getDAO(param.getValor());
                listService = dao.userGroups();
            } catch (GossanMapperException gos) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), gos);
            } finally {
                try {
                    if (dao != null)
                        RadiusDAO.closeDao(dao);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }
        }
        return listService;
    }

    private synchronized IRadiusDAO getDAO(String queryString) throws GossanMapperException {
        RadiusDAO dao = null;
        Connection conn = null;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            conn = DriverManager.getConnection(queryString);
            dao = new RadiusGeneralDAO(conn);
        } catch (ClassNotFoundException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } catch (SQLException ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        }

        return dao;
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
