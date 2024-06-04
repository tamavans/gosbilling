package es.gossan.gosbilling.clientes.cc.business;

import java.io.File;
import java.net.FileNameMap;
import java.net.URLConnection;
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
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.bean.EstadosDocumentoEnum;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.GestionDocumentalCCMapper;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.activation.MimetypesFileTypeMap;

public class GestionDocumentalCCBusiness extends AdapterBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper>
        implements IGestionDocumentalCCBusiness {

    private static final long serialVersionUID = 1991198278135954896L;
    private static final Logger logger = Logger.getLogger(GestionDocumentalCCBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    private transient IGestionDocumentalStrategy strategy = null;

    @Override
    public void init() {
        try {
            ParamGSDTO ele = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDOCUMENTAL_STORE);
            if (ele != null && !StringUtils.isBlank(ele.getValor()) && "GDRIVE".equals(ele.getValor())) {
                ele = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDRIVE_KEY_FILE);
                String pkFile = ele.getValor();
                ele = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDRIVE_KEY_FOLDER);
                if (ele == null || StringUtils.isBlank(ele.getValor())) {
                    GDGDrive gdTemp = new GDGDrive(pkFile, "");
                    GosUserDTO gu = JSFUtils.instance.getUser();
                    String directory = gdTemp.createDirectory(gu.getConnectionProfile().name());
                    ele = new ParamGSDTO();
                    ele.setKey(FinalParamGSEnum.GDRIVE_KEY_FOLDER.name());
                    ele.setValor(directory);
                    ele.setDescripcion("Id directorio gestión documental en GDRIVE");
                    paramGSBusiness.create(ele);
                    strategy = gdTemp;

                } else {
                    strategy = new GDGDrive(pkFile, ele.getValor());
                }

            } else {
                ele = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDOCUMENTAL_PWD);
                if (ele != null && !StringUtils.isBlank(ele.getValor())) {
                    strategy = new GDDisk(ele.getValor());
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void beforeCreate(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
        if (dto.getIndEstado() == null) {
            dto.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());
        }
    }

    @Override
    protected void afterCreate(GestionDocumentalCCDTO dto, GestionDocumentalCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getBinFichero() != null) {
            strategy.persistFile(dto);
        }
    }

    @Override
    protected void afterDelete(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        strategy.deleteFile(dto);

        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + dto.getCodCliente() + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.BORRAR_DOCUMENTO.name());
        log.setClase(GestionDocumentalCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getIndEstado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            getDao().modificarEstado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        try {
            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(String.valueOf(dto.getId()));
            log.setDescription("Documento [ id:" + dto.getId() + " ; estado: " + dto.getIndEstado() + " ] ");
            log.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR_ESTADO_DOCUMENTO.name());
            log.setClase(GestionDocumentalCCBusiness.class);
            logCCBusiness.create(log);
        } catch (RuleException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void beforeModify(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            return getDao().obtenerComboTipos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambioCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validar(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        if (dto.getCodCliente() == null && dto.getCodCliente().longValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Falta el código de cliente.");
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_VAL_NOMBRE));
        }

        dto.setFecFichero(new Date());
    }

    @Override
    public StreamDTO getFile(GestionDocumentalCCDTO dto) {
        if (dto != null && dto.getId() != null) {
            try {
                if (StringUtils.isBlank(dto.getName())) {
                    dto = findById(dto);
                }

                if (dto.getBinFichero() == null || dto.getBinFichero().length == 0) {
                    dto.setBinFichero(strategy.readFile(dto));
                }

                return new StreamDTO(dto.getBinFichero(), getContentTypeFromFilename(dto.getName()), dto.getName());
            } catch (Exception e) {
                dto.setBinFichero(null);
                logger.error(UtilsEnum.instance.toStringObject(dto), e);
            }
        }
        return null;
    }

    @Override
    public byte[] getBytesFile(GestionDocumentalCCDTO dto) {
        if (dto != null && dto.getId() != null) {
            try {
                return strategy.readFile(dto);
            } catch (Exception e) {
                dto.setBinFichero(null);
                logger.error(UtilsEnum.instance.toStringObject(dto), e);
            }
        }
        return new byte[0];
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private String getContentTypeFromFilename(String filename) {
        File file = new File(filename);

        FileNameMap fileNameMap = URLConnection.getFileNameMap();
        String mimeType = fileNameMap.getContentTypeFor(file.getName());

        if (StringUtils.isBlank(mimeType)) {
            MimetypesFileTypeMap fileTypeMap = new MimetypesFileTypeMap();
            mimeType = fileTypeMap.getContentType(file.getName());
        }

        return mimeType;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}