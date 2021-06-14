package es.gossan.gosbilling.integration.iptv.business;

import java.sql.DriverManager;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integration.iptv.dao.IIPTVIntegrationDAO;
import es.gossan.gosbilling.integration.iptv.dao.IPTVIntegrationDAO;
import es.gossan.gosbilling.integration.iptv.dto.IPTVIntegrationDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.IIPTVPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.IPTVPRDTO;

public class IPTVIntegrationBusiness implements IIPTVIntegrationBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4264740453770842875L;
    private static final Logger logger = Logger.getLogger(IPTVIntegrationBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private IIPTVPRBusiness iptvPRBusiness;

    public void init() {
    }

    private IIPTVIntegrationDAO getDAO() {
        IIPTVIntegrationDAO dao = null;
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPTV_CONN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                Class.forName("com.mysql.jdbc.Driver");
                dao = new IPTVIntegrationDAO(DriverManager.getConnection(StringUtils.trim(param.getValor())));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return dao;
    }

    @Override
    public void createUser(IPTVIntegrationDTO dto) throws RuleException, BusinessException {

        if (dto == null || StringUtils.isBlank(dto.getCodAbonado())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IPTV_OBL_NAME));
        }
        if (StringUtils.isBlank(dto.getLastName())) {
            dto.setLastName("");
            // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IPTV_OBL_LASTNAME));
        }
        // if (StringUtils.isBlank(dto.getUsername())) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IPTV_OBL_USER_NAME));
        // }
        // if (StringUtils.isBlank(dto.getPass())) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IPTV_OBL_PASS));
        // }

        IIPTVIntegrationDAO dao = getDAO();
        try {
            dto.setUsername(String.valueOf(System.currentTimeMillis()));
            dto.setPass(DigestUtilsEnum.instance.getStringMessageDigest("0143", AlgorithmDigest.MD5));

            dao.createUser(dto);
            dto.setUserid(dao.getUserId(dto));
            dto.setPass(DigestUtilsEnum.instance.getStringMessageDigest(dto.getPass() + String.valueOf(dto.getUserid()), AlgorithmDigest.MD5));
            dto.setUsername(String.valueOf(dto.getUserid()));
            dao.updatePasswd(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } finally {
            dao.closeConn();
        }
    }

    @Override
    public void createUserPackage(IPTVIntegrationDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodAbonado())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IPTV_OBL_NAME));
        }

        dto.setUsername(getUsername(dto.getCodAbonado()));
        if (dto.getServices() != null && !dto.getServices().isEmpty()) {
            IIPTVIntegrationDAO dao = getDAO();
            try {
                dto.setUserid(dao.getUserId(dto));

                dao.deleteUserPackage4User(dto);
                List<IPTVPRDTO> list = null;
                for (Long services : dto.getServices()) {
                    list = iptvPRBusiness.find(new IPTVPRDTO(services));
                    if (list != null && !list.isEmpty()) {
                        for (IPTVPRDTO ele : list) {
                            dto.setPackId(ele.getCodIPTV());
                            dao.createUserPackage(dto);
                        }
                    }
                }
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } finally {
                dao.closeConn();
            }
        }
    }

    @Override
    public void deleteUser(IPTVIntegrationDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        IIPTVIntegrationDAO dao = getDAO();
        try {
            dto.setUsername(getUsername(dto.getCodAbonado()));
            dto.setUserid(dao.getUserId(dto));

            dao.deleteUserPackage4User(dto);
            dao.deleteUser(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } finally {
            dao.closeConn();
        }
    }

    @Override
    public boolean existsUser(IPTVIntegrationDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodAbonado())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        IIPTVIntegrationDAO dao = getDAO();
        try {
            dto.setUsername(getUsername(dto.getCodAbonado()));
            return dao.getUserId(dto) != null;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } finally {
            dao.closeConn();
        }
    }

    private String getUsername(String codAbonado) {
        return StringUtils.substringAfter(codAbonado, "STB");
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @return the iptvPRBusiness
     */
    public final IIPTVPRBusiness getIptvPRBusiness() {
        return iptvPRBusiness;
    }

    /**
     * @param iptvPRBusiness
     *            the iptvPRBusiness to set
     */
    public final void setIptvPRBusiness(IIPTVPRBusiness iptvPRBusiness) {
        this.iptvPRBusiness = iptvPRBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
