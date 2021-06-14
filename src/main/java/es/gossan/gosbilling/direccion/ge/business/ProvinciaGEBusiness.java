package es.gossan.gosbilling.direccion.ge.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.direccion.ge.mapper.ProvinciaGEMapper;
import es.gossan.gosbilling.facturas.bi.business.IZonaImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IZonaImpositivaProvinciaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaProvinciaBIDTO;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class ProvinciaGEBusiness extends AdapterBasicBusiness<ProvinciaGEDTO, ProvinciaGEMapper> implements IProvinciaGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 851064055401237838L;
    private static final Logger logger = Logger.getLogger(ProvinciaGEBusiness.class);

    private IZonaImpositivaBIBusiness zonaImpositivaBIBusiness;
    private IZonaImpositivaProvinciaBIBusiness zonaImpositivaProvinciaBIBusiness;
    private ISSHBusiness sshBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId()) && !dto.getId().equals(item.getId())) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PROV));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(ProvinciaGEDTO dto, ProvinciaGEDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;
        Calendar calendar;

        calendar = Calendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR) - 1, 0, 1, 0, 0, 0);

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(created.getId());
        if (created.getZonaImpositiva() == null || created.getZonaImpositiva().getId() == null) {
            List<ZonaImpositivaBIDTO> zList = zonaImpositivaBIBusiness.obtenerZonaImpositivaDefault();
            if (zList != null && !zList.isEmpty()) {
                zonaImpositivaProvincia.setCodZonaImpositiva(zList.get(0).getId());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Se solicita crear una provincia sin zona impositiva.");
            }
        } else {
            zonaImpositivaProvincia.setCodZonaImpositiva(created.getZonaImpositiva().getId());
        }
        zonaImpositivaProvincia.setFecDesde(calendar.getTime());

        zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvincia);

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    if (sshBusiness.comprobarEstadoProceso()) {
                        sshBusiness.pararProcesoFactuacion();
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

            }
        }).start();
    }

    @Override
    protected void afterModify(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaOld;
        List<ZonaImpositivaProvinciaBIDTO> listZonaImpositivaProvincia;
        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaNew;
        Date fechaModificacion = new Date();
        /*
         * Busco la última estrada de la zona impositiva de la provincia
         */
        zonaImpositivaProvinciaOld = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvinciaOld.setCodProvincia(dto.getId());

        listZonaImpositivaProvincia = zonaImpositivaProvinciaBIBusiness.find(zonaImpositivaProvinciaOld);

        if (listZonaImpositivaProvincia != null) {
            /*
             * Sólo puede existir una tupla
             */
            if (listZonaImpositivaProvincia.size() > 1) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Se ha encontrado más de una Zona Impositiva para una Provincia para el último COD_SEC");
            }

            zonaImpositivaProvinciaOld = listZonaImpositivaProvincia.get(0);
        }
        /*
         * Si la zona impositiva no ha sufrido cambio no hacemos nada
         */
        if (dto.getZonaImpositiva().getId() != zonaImpositivaProvinciaOld.getCodZonaImpositiva()) {
            zonaImpositivaProvinciaOld.setFecHasta(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.modify(zonaImpositivaProvinciaOld);
            /*
             * Creo la nueva entrada con la fecha de cambio
             */
            zonaImpositivaProvinciaNew = new ZonaImpositivaProvinciaBIDTO();
            zonaImpositivaProvinciaNew.setCodProvincia(dto.getId());
            zonaImpositivaProvinciaNew.setCodZonaImpositiva(dto.getZonaImpositiva().getId());
            zonaImpositivaProvinciaNew.setFecDesde(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvinciaNew);
        }
    }

    @Override
    protected void afterDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(dto.getId());

        zonaImpositivaProvinciaBIBusiness.delete(zonaImpositivaProvincia);
    }

    public final IZonaImpositivaProvinciaBIBusiness getZonaImpositivaProvinciaBIBusiness() {
        return zonaImpositivaProvinciaBIBusiness;
    }

    public final void setZonaImpositivaProvinciaBIBusiness(IZonaImpositivaProvinciaBIBusiness zonaImpositivaProvinciaBIBusiness) {
        this.zonaImpositivaProvinciaBIBusiness = zonaImpositivaProvinciaBIBusiness;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public IZonaImpositivaBIBusiness getZonaImpositivaBIBusiness() {
        return zonaImpositivaBIBusiness;
    }

    public void setZonaImpositivaBIBusiness(IZonaImpositivaBIBusiness zonaImpositivaBIBusiness) {
        this.zonaImpositivaBIBusiness = zonaImpositivaBIBusiness;
    }
}
