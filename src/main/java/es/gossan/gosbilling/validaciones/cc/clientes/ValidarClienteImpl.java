package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteCCMapper;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    private static Logger LOGGER = Logger.getLogger(ValidarClienteImpl.class);
    private ClienteCCMapper dao;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        if (cliente != null) {
            // Validación num dias vencimiento
            if (StringUtils.isBlank(cliente.getNumDiasvenc())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
            }

            validarFromaPago(cliente);
            checkNumDiasVenc(cliente);

            generarUsuarioAreaCliente(cliente);
            validarUsuarioWeb(cliente);
        }

    }

    void generarUsuarioAreaCliente(ClienteCCDTO cliente) {
        if (StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_USUARIO_AREA_CLIENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    if (StringUtils.equals(Constantes.AreaCliente.USUARIO_DNI, param.getValor())) {
                        cliente.setTxtUsuarioWeb(cliente.getTxtIndfiscal());
                    } else {
                        // if (StringUtils.equals(Constantes.AreaCliente.USUARIO_COD_CLIENTE, param.getValor()))
                        cliente.setTxtUsuarioWeb(String.valueOf(cliente.getCodCliente()));
                    }
                    cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(12));
                }
            } catch (BusinessException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    /**
     * @param cliente
     * @throws RuleException
     */
    void validarFromaPago(ClienteCCDTO cliente) throws RuleException {
        int codNum = 0;
        try {
            codNum = Integer.parseInt(cliente.getNumDiasvenc());
        } catch (Exception ex) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
        }
        if (cliente.getFormapago() != null && cliente.getFormapago().getCodN19() != null && cliente.getFormapago().getCodN19().intValue() > 0
                && codNum <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_NDVENC));
        }
    }

    void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {

        // Validamos el usu web
        if (dto.getTxtUsuarioWeb() != null && !StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            Long valor = null;
            try {
                valor = getDao().buscarWebUserUnico(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (valor != null && valor.longValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
            }
        }
    }

    private void checkNumDiasVenc(ClienteCCDTO dto) throws RuleException {
        if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null && dto.getNumSerie().getId() > 0) {
            if (!StringUtils.isBlank(dto.getNumDiasvenc())) {
                int i = -1;
                try {
                    i = Integer.parseInt(dto.getNumDiasvenc());
                } catch (Exception ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
                if (i < 1 || i > 366) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NUM_DIAS_VENC_NVALID));
                }
            }
        }
    }

    /**
     * @return the dao
     */
    public ClienteCCMapper getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public void setDao(ClienteCCMapper dao) {
        this.dao = dao;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
