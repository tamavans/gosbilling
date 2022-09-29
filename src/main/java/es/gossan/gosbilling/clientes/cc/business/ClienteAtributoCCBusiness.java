package es.gossan.gosbilling.clientes.cc.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteAtributoCCMapper;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ClienteAtributoCCBusiness extends AdapterBasicBusiness<ClienteAtributoCCDTO, ClienteAtributoCCMapper>
        implements IClienteAtributoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5705437809522537611L;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        dto.setFecSistema(new Date());

        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }
    }

    @Override
    protected void beforeModify(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        dto.setFecSistema(new Date());
        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteAtributoCCDTO persistir(ClienteAtributoCCDTO dto) throws BusinessException, RuleException {
        if (dto.getAtributo() != null) {
            // comprobar si existe
            // obtener la secuencia máxima. --> exists (codCliente, y codAtributo)
            //
            int sec;
            try {
                sec = getDao().exists(dto);

                if (sec <= 0) {
                    dto.setId(1l);
                    this.create(dto);
                } else {
                    if (dto.getAtributo().getHistorico() != null && dto.getAtributo().getHistorico().intValue() == 1) {
                        // crear
                        dto.setId(sec + 1l);
                        this.create(dto);
                    } else {
                        // modificar
                        this.modify(dto);
                    }
                }

            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return dto;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException, RuleException {
        List<ClienteAtributoCCDTO> resultado = null;
        try {
            if (dto.getCliente() == null || dto.getCliente().getId() == null || dto.getCliente().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        new Exception("obtenerAtributosCliente(ClienteAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosCliente(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return resultado;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException {
        List<ClienteAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return list;
    }

    @Override
    protected void beforeFindById(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String findMaxValue(ClienteAtributoCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            return getDao().findMaxValue(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String obtenerIdiomaCliente(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta identificador cliente");
        }

        ParamGSDTO vParam = null;
        String vLanguageCountry = null;
        ClienteAtributoCCDTO vClienteAtributo = new ClienteAtributoCCDTO();
        vClienteAtributo.setCliente(cliente);
        vClienteAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));

        List<ClienteAtributoCCDTO> vClienteAtributos;
        try {
            vClienteAtributos = getDao().find(vClienteAtributo);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
            vLanguageCountry = vClienteAtributos.get(0).getName();
        } else {
            vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

            if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                vLanguageCountry = vParam.getValor();
            }
        }

        if (!StringUtils.isBlank(vLanguageCountry)) {
            return vLanguageCountry;
        } else {
            return String.format("%s_%s", Constantes.DEFAULT_LOCALE_LANG, Constantes.DEFAULT_LOCALE_COUNTRY);
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}