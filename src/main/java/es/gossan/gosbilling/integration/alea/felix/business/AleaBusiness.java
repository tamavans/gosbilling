package es.gossan.gosbilling.integration.alea.felix.business;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.FelixUtilsEnum;
import es.gossan.alea.felix.rest.IFacadeAlea;
import es.gossan.alea.felix.rest.dto.CPEStatusDTO;
import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.CustomerNewDTO;
import es.gossan.alea.felix.rest.dto.CustomerTechnicalInfoReportDTO;
import es.gossan.alea.felix.rest.dto.CustomerUPDTO;
import es.gossan.alea.felix.rest.dto.DialContextDTO;
import es.gossan.alea.felix.rest.dto.LineDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupUPDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.alea.felix.rest.exception.RESTAleaException;
import es.gossan.alea.felix.rest.request.RequestCPEStatus;
import es.gossan.alea.felix.rest.request.RequestCustomer;
import es.gossan.alea.felix.rest.request.RequestCustomerTechnicalInfoReport;
import es.gossan.alea.felix.rest.request.RequestPackage;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IDireccionClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public class AleaBusiness implements IAleaBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4271205445407806841L;

    private static final Logger logger = Logger.getLogger(AleaBusiness.class);

    private ILogCCBusiness logCCBusiness;
    private IFelixConnectionBusiness felixConnectionBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IFacadeAlea facadeAlea;

    private FelixPRDTO conn = null;

    public AleaBusiness() {
    }

    public void init() {
    }

    private String getIdExterno(ClienteCCDTO cliente) {
        if (felixConnectionBusiness.isShareConn(conn))
            return new StringBuilder(conn.getPerfil()).append(FelixUtilsEnum.TOKEN_ID_SEPARATOR).append(cliente.getId()).toString();
        return String.valueOf(cliente.getId());
    }

    @Override
    public void configure(ClienteCCDTO cliente) throws RuleException, BusinessException {
        DireccionCCDTO dirInstalacion = new DireccionCCDTO();
        dirInstalacion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor(), TipoDireccionEnum.INSTALACION.name()));
        DireccionClienteCCDTO direccionCliente = new DireccionClienteCCDTO(cliente, dirInstalacion);
        List<DireccionClienteCCDTO> list = direccionClienteCCBusiness.find(direccionCliente);
        if (list != null && !list.isEmpty()) {
            conn = felixConnectionBusiness.getConnection(list.get(0).getDireccion());
        } else {
            conn = felixConnectionBusiness.getConnection();
        }
    }

    @Override
    public FelixPRDTO connectionInfo() {
        return conn;
    }

    public String connectionID() {
        if (conn != null) {
            return new StringBuilder(StringUtils.isBlank(conn.getName()) ? "DEFAULT" : conn.getName()).append("@")
                    .append(StringUtils.substringBetween(conn.getUrl(), "//", "/")).toString();

        }
        return "";
    }

    /**
     * Si existe devuelve su id, en caso contrario devuelve null
     * 
     * @param cliente
     * @return
     */
    public String existeCliente(ClienteCCDTO cliente) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        CustomerDTO c = null;
        if (cliente != null && cliente.getId() != null) {
            c = new CustomerDTO();
            request.setCliente(c);
            request.getCliente().setExternal_id(getIdExterno(cliente));
            try {
                c = facadeAlea.obtenerClienteExternalID(request);
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return (c != null && !StringUtils.isBlank(c.getId())) ? c.getId() : null;
    }

    public void eliminarCliente(ClienteCCDTO cliente) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        if (cliente != null && cliente.getId() != null) {
            request.setCliente(new CustomerDTO());
            request.getCliente().setExternal_id(getIdExterno(cliente));
            try {
                facadeAlea.eliminarExternalID(request);
                LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
                log.setFecOperacion(new Date());
                log.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR_CLIENTE_FELIX.name());
                log.setClase(AleaBusiness.class);
                try {
                    logCCBusiness.create(log);
                } catch (RuleException e) {
                    logger.error("Error, no se restró en cclog elimianr cliente felix",
                            new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
    }

    public CustomerDTO actualizarCliente(ClienteCCDTO cliente) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        CustomerDTO c = null;
        if (cliente != null && cliente.getId() != null) {
            request.setCliente(new CustomerDTO());
            request.getCliente().setExternal_id(getIdExterno(cliente));

            try {
                request.setCliente(facadeAlea.obtenerClienteExternalID(request));
                if (request.getCliente() != null) {
                    request.setClienteUpdate(new CustomerUPDTO());

                    String direccion = "";
                    DireccionCCConverter dirConverter = new DireccionCCConverter();

                    if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
                        for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                            if (d.getDireccion() != null && d.getDireccion().getTipoDireccion() != null
                                    && d.getDireccion().getTipoDireccion().getId() != null
                                    && d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor()) {
                                direccion = dirConverter.getAsString(FacesContext.getCurrentInstance(), null, d.getDireccion());
                                break;
                            }
                        }
                    }
                    request.getClienteUpdate().setAddress(StringUtils.replace(direccion, "\n", ""));
                    direccion = null;

                    String aux = "";
                    if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
                        aux = cliente.getTxtNumtelf1();
                    }
                    if (!StringUtils.isBlank(cliente.getTxtNumtelf2())) {
                        aux += "; " + cliente.getTxtNumtelf2();
                    }
                    request.getClienteUpdate().setContact_phone(aux);
                    request.getClienteUpdate().setCustomer_notes(cliente.getTxtObservaciones());

                    request.getClienteUpdate().setName(cliente.getTxtNombre());

                    aux = "";
                    if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                        aux = cliente.getTxtApellido();
                    }
                    if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                        aux += " " + cliente.getTxtLastApellido();
                    }
                    request.getClienteUpdate().setSurname(aux);
                    aux = null;
                    request.getClienteUpdate().setExternal_id(getIdExterno(cliente));

                    facadeAlea.actualizarCliente(request);
                    request.setClienteUpdate(null);
                    c = facadeAlea.obtenerCliente(request);
                    if (StringUtils.containsIgnoreCase(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR)) {
                        c.setExternal_id(StringUtils.substringAfter(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR));
                    }
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return c;
    }

    public CustomerDTO obtenerCliente(String idgossan) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        CustomerDTO c = null;
        if (!StringUtils.isBlank(idgossan)) {
            c = new CustomerDTO();
            request.setCliente(c);
            request.getCliente().setExternal_id(getIdExterno(new ClienteCCDTO(Long.parseLong(idgossan))));
            try {
                c = facadeAlea.obtenerClienteExternalID(request);
                if (c != null && StringUtils.containsIgnoreCase(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR)) {
                    c.setExternal_id(StringUtils.substringAfter(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR));
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return c;
    }

    public CustomerDTO obtenerClienteIDFelix(String id) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        CustomerDTO c = null;
        if (!StringUtils.isBlank(id)) {
            c = new CustomerDTO();
            request.setCliente(c);
            try {
                request.getCliente().setId(URLEncoder.encode(StringUtils.replace(id, " ", ""), "UTF-8"));
            } catch (UnsupportedEncodingException e1) {
                request.getCliente().setId(StringUtils.replace(id, " ", ""));
                logger.error(e1.getMessage(), e1);
            }
            try {
                c = facadeAlea.obtenerCliente(request);
                if (c != null && StringUtils.containsIgnoreCase(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR)) {
                    c.setExternal_id(StringUtils.substringAfter(c.getExternal_id(), FelixUtilsEnum.TOKEN_ID_SEPARATOR));
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return c;
    }

    public void crearClienteFelix(CustomerNewDTO dto) throws BusinessException, RuleException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());

        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        if (dto.getProduct_package_templates_ids() == null || dto.getProduct_package_templates_ids().isEmpty()) {
            // es obligatorio seleccionar almenos una plantilla
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_E_TEMPLATE));
        }
        if (dto.getTechnical_data() != null) {
            if (dto.getTechnical_data().getHuawei_gpon() != null) {
                if (StringUtils.isBlank(dto.getTechnical_data().getHuawei_gpon().getSerial_number())) {
                    // falta el número de serie.
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_E_NUMSERIES));
                }
                // evitamos mandar null
                dto.getTechnical_data().getHuawei_gpon()
                        .setWifi_password_active(Boolean.TRUE.equals(dto.getTechnical_data().getHuawei_gpon().getWifi_password_active()));
            }

            if (dto.getTechnical_data().getVoip() != null && !dto.getTechnical_data().getVoip().isEmpty()) {
                for (LineDTO item : dto.getTechnical_data().getVoip()) {
                    if (StringUtils.isBlank(item.getCli())) {
                        // el campo cli es obligatorio
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_E_CLI));
                    }
                    if (StringUtils.isBlank(item.getDial_context())) {
                        // el campo dial context es obligatorio
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_E_DIAL));
                    }

                    item.setMailbox_active(Boolean.TRUE.equals(item.getMailbox_active()));
                    item.setPbx_extension(Boolean.TRUE.equals(item.getPbx_extension()));
                    item.setHide_caller(Boolean.TRUE.equals(item.getHide_caller()));
                }
            }
        }

        String oldID = dto.getExternal_id();
        try {
            dto.setExternal_id(getIdExterno(new ClienteCCDTO(Long.parseLong(dto.getExternal_id()))));
            request.setClienteNew(dto);
            facadeAlea.nuevoCliente(request);
        } catch (RESTAleaException e) {
            if (request.getError() != null && !StringUtils.isBlank(request.getError().getMessage())) {
                throw new RuleException(request.getError().getMessage());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        } finally {
            dto.setExternal_id(oldID);
        }
    }

    public boolean asociarCliente(CustomerDTO dto, String idgossan) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        CustomerDTO c = null;
        CustomerUPDTO cupdate = null;
        boolean asociar = false;
        if (!StringUtils.isBlank(idgossan) && dto != null && !StringUtils.isBlank(dto.getId())) {
            try {
                request.setCliente(dto);
                c = facadeAlea.obtenerCliente(request);
                if (c != null) {
                    // actualizamos pero solo cambiamos el idexterno para buscarlo directamente sin interacción del usuario.
                    cupdate = new CustomerUPDTO();
                    cupdate.setAddress(c.getAddress());
                    cupdate.setContact_phone(c.getContact_phone());
                    cupdate.setCustomer_notes(c.getCustomer_notes());
                    cupdate.setExternal_id(getIdExterno(new ClienteCCDTO(Long.parseLong(idgossan))));
                    cupdate.setName(c.getName());
                    cupdate.setSurname(c.getSurname());
                    request.setClienteUpdate(cupdate);
                    facadeAlea.actualizarCliente(request);
                    asociar = true;
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return asociar;
    }

    public ProductPackageGroupDTO obtenerPaquete(String id) throws BusinessException {
        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());
        ProductPackageGroupDTO c = null;
        if (!StringUtils.isBlank(id)) {
            request.setProductPacakgeGroup(new ProductPackageGroupDTO());
            request.getProductPacakgeGroup().setId(id);
            try {
                c = facadeAlea.obtenerPackagesGroup(request);
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
        return c;
    }

    public void addProductPackages(String idFelix, ProductPackageGroupUPDTO paqueteUP) throws BusinessException, RuleException {
        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());
        try {
            request.setPpGroupUpdate(paqueteUP);
            try {
                new java.net.URL(idFelix);
                request.setCustomerID(StringUtils.substringAfterLast(idFelix, "/"));
            } catch (Exception ex) {
                request.setCustomerID(idFelix);
            }
            facadeAlea.addProductPackageGroup(request);
        } catch (RESTAleaException e) {
            if (request.getError() != null && !StringUtils.isBlank(request.getError().getMessage())) {
                throw new RuleException(request.getError().getMessage());
            }
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public void actualizarProductPackages(ProductPackageGroupDTO paquete, ProductPackageGroupUPDTO paqueteUP)
            throws BusinessException, RuleException {
        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());
        try {
            request.setPpGroupUpdate(paqueteUP);
            request.setProductPacakgeGroup(paquete);
            facadeAlea.actualizarProductPackageGroup(request);
        } catch (RESTAleaException e) {
            if (request.getError() != null && !StringUtils.isBlank(request.getError().getMessage())) {
                throw new RuleException(request.getError().getMessage());
            }
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public void actualizarPaquete(List<WrapperDTO<ProductPackageGroupUPDTO, String>> dtoList) throws BusinessException {

        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());

        try {
            for (WrapperDTO<ProductPackageGroupUPDTO, String> item : dtoList) {
                request.setPpGroupUpdate(item.getDto());
                request.setProductPacakgeGroup(new ProductPackageGroupDTO());
                request.getProductPacakgeGroup().setId(item.getValue());
                this.facadeAlea.actualizarProductPackageGroup(request);
            }
        } catch (RESTAleaException e) {

        }

    }

    public List<DialContextDTO> obtenerDialConext() throws BusinessException {
        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());
        try {
            List<DialContextDTO> list = facadeAlea.obtenerDialContext(request);
            if (list != null)
                // Collections.sort(list, (d1, d2) -> d1.getName().compareTo(d2.getName()));
                Collections.sort(list, new Comparator<DialContextDTO>() {

                    @Override
                    public int compare(DialContextDTO d1, DialContextDTO d2) {
                        return d1.getName().compareTo(d2.getName());
                    }
                });
            return list;
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public List<WrapperDTO<String, String>> obtenerMailBoxLanguage() {
        List<WrapperDTO<String, String>> list = new ArrayList<>();
        list.add(new WrapperDTO<String, String>("de",
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_MAILBOX_LOCALE + "de")));
        list.add(new WrapperDTO<String, String>("es",
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_MAILBOX_LOCALE + "es")));
        list.add(new WrapperDTO<String, String>("fr",
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_MAILBOX_LOCALE + "fr")));
        list.add(new WrapperDTO<String, String>("en",
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_MAILBOX_LOCALE + "en")));

        return list;
    }

    public List<ProductPackageTemplateDTO> obtenerProductPackageTemplate() throws BusinessException {
        RequestPackage request = new RequestPackage(conn.getToken(), conn.getUrl());
        try {
            return facadeAlea.obtenerPackagesTemplate(request);
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public void desactivarCliente(ClienteCCDTO cliente) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        if (cliente != null && cliente.getId() != null) {
            request.setCliente(new CustomerDTO());
            request.getCliente().setExternal_id(getIdExterno(cliente));
            try {
                CustomerDTO item = facadeAlea.obtenerClienteExternalID(request);

                if (item.getProduct_package_groups() != null) {

                    RequestPackage rpack = new RequestPackage(conn.getToken(), conn.getUrl());
                    for (String idt : item.getProduct_package_groups()) {
                        rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
                        rpack.getProductPacakgeGroup().setId(idt);
                        rpack.setPpGroupUpdate(FelixUtilsEnum.instance.toPPGUpdate(facadeAlea.obtenerPackagesGroup(rpack)));
                        rpack.getPpGroupUpdate().setActive(Boolean.FALSE);

                        facadeAlea.actualizarProductPackageGroup(rpack);
                    }
                }

                LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
                log.setFecOperacion(new Date());
                log.setTxtOperacion(LogCCBusiness.OPERACION.DESACTIVAR_CLIENTE_FELIX.name());
                log.setClase(AleaBusiness.class);
                try {
                    logCCBusiness.create(log);
                } catch (RuleException e) {
                    logger.error("Error, no se restró en cclog elimianr cliente felix",
                            new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
    }

    public void activarCliente(ClienteCCDTO cliente) throws BusinessException {
        RequestCustomer request = new RequestCustomer(conn.getToken(), conn.getUrl());
        if (cliente != null && cliente.getId() != null) {
            request.setCliente(new CustomerDTO());
            request.getCliente().setExternal_id(getIdExterno(cliente));
            try {
                CustomerDTO item = facadeAlea.obtenerClienteExternalID(request);

                if (item.getProduct_package_groups() != null) {

                    RequestPackage rpack = new RequestPackage(conn.getToken(), conn.getUrl());
                    for (String idt : item.getProduct_package_groups()) {
                        rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
                        rpack.getProductPacakgeGroup().setId(idt);
                        rpack.setPpGroupUpdate(FelixUtilsEnum.instance.toPPGUpdate(facadeAlea.obtenerPackagesGroup(rpack)));
                        rpack.getPpGroupUpdate().setActive(Boolean.TRUE);

                        facadeAlea.actualizarProductPackageGroup(rpack);
                    }
                }

                LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
                log.setFecOperacion(new Date());
                log.setTxtOperacion(LogCCBusiness.OPERACION.ACTIVAR_CLIENTE_FELIX.name());
                log.setClase(AleaBusiness.class);
                try {
                    logCCBusiness.create(log);
                } catch (RuleException e) {
                    logger.error("Error, no se restró en cclog elimianr cliente felix",
                            new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
                }
            } catch (RESTAleaException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
            }
        }
    }

    public void desactivarONT(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException {
        try {
            RequestPackage rpack = new RequestPackage(conn.getToken(), conn.getUrl());
            rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
            rpack.getProductPacakgeGroup().setId(productPacakge.getId());
            ProductPackageGroupDTO ppg = facadeAlea.obtenerPackagesGroup(rpack);
            if (Boolean.TRUE.equals(ppg.getActive())) {
                rpack.setPpGroupUpdate(FelixUtilsEnum.instance.toPPGUpdate(ppg));

                rpack.getPpGroupUpdate().setActive(Boolean.FALSE);

                facadeAlea.actualizarProductPackageGroup(rpack);

                LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
                log.setFecOperacion(new Date());
                log.setTxtOperacion(LogCCBusiness.OPERACION.DESACTIVAR_ONT_FELIX.name());
                log.setClase(AleaBusiness.class);
                try {
                    logCCBusiness.create(log);
                } catch (RuleException e) {
                    logger.error("Error, no se restró en cclog elimianr cliente felix",
                            new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
                }
            }
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }

    }

    public void activarONT(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException {
        try {
            RequestPackage rpack = new RequestPackage(conn.getToken(), conn.getUrl());
            rpack.setProductPacakgeGroup(new ProductPackageGroupDTO());
            rpack.getProductPacakgeGroup().setId(productPacakge.getId());
            ProductPackageGroupDTO ppg = facadeAlea.obtenerPackagesGroup(rpack);
            if (Boolean.FALSE.equals(ppg.getActive())) {
                rpack.setPpGroupUpdate(FelixUtilsEnum.instance.toPPGUpdate(ppg));

                rpack.getPpGroupUpdate().setActive(Boolean.TRUE);

                facadeAlea.actualizarProductPackageGroup(rpack);

                LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
                log.setFecOperacion(new Date());
                log.setTxtOperacion(LogCCBusiness.OPERACION.ACTIVAR_ONT_FELIX.name());
                log.setClase(AleaBusiness.class);
                try {
                    logCCBusiness.create(log);
                } catch (RuleException e) {
                    logger.error("Error, no se restró en cclog elimianr cliente felix",
                            new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
                }
            }
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }

    }

    public void eliminarPaquete(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException {
        // https://{NETWORK}flx1.aleasoluciones.com:9199/{NETWORK}/product_package_group/{PRODUCT_PACKAGE_GROUP_ID}
        try {
            RequestPackage rp = new RequestPackage(conn.getToken(), conn.getUrl());
            rp.setProductPacakge(new ProductPackageDTO());
            try {
                new java.net.URL(productPacakge.getId());
                rp.getProductPacakge().setId(StringUtils.substringAfterLast(productPacakge.getId(), "/"));
            } catch (Exception e) {
                rp.getProductPacakge().setId(productPacakge.getId());
            }
            facadeAlea.eliminarPPG(rp);
            LogCCDTO log = LogCCBusiness.getClienteASLogCCBusiness(cliente);
            log.setFecOperacion(new Date());
            String serialN = "";
            for (ProductPackageDTO p : productPacakge.getProduct_packages()) {
                if (!StringUtils.isBlank(p.getSerial_number())) {
                    serialN = p.getSerial_number();
                    break;
                }
            }
            log.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR_PPG_FELIX.name() + " [SERIAL NUMBER: " + serialN + "]");
            log.setClase(AleaBusiness.class);
            try {
                logCCBusiness.create(log);
            } catch (RuleException e) {
                logger.error("Error, no se restró en cclog elimianr cliente felix",
                        new BusinessException("Error, no se restró en cclog elimianr cliente felix", e));
            }
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public CPEStatusDTO cpeStatus(String serialNumber) throws BusinessException {
        RequestCPEStatus request = new RequestCPEStatus(conn.getToken(), conn.getUrl(), serialNumber);
        try {
            return facadeAlea.cpeStatus(request);
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    public CustomerTechnicalInfoReportDTO customerTechnicalInfoReport(String serialNumber) throws BusinessException {
        RequestCustomerTechnicalInfoReport request = new RequestCustomerTechnicalInfoReport(conn.getToken(), conn.getUrl(), serialNumber);
        try {
            return facadeAlea.customerTechnicalInfoReport(request);
        } catch (RESTAleaException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_ALEA_FELIX.getCode(), e, new String[] { e.getMessage() });
        }
    }

    /**
     * @return the facadeAlea
     */
    public IFacadeAlea getFacadeAlea() {
        return facadeAlea;
    }

    /**
     * @param facadeAlea
     *            the facadeAlea to set
     */
    public void setFacadeAlea(IFacadeAlea facadeAlea) {
        this.facadeAlea = facadeAlea;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public IFelixConnectionBusiness getFelixConnectionBusiness() {
        return felixConnectionBusiness;
    }

    public void setFelixConnectionBusiness(IFelixConnectionBusiness felixConnectionBusiness) {
        this.felixConnectionBusiness = felixConnectionBusiness;
    }

    public IDireccionClienteCCBusiness getDireccionClienteCCBusiness() {
        return direccionClienteCCBusiness;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

}
