package es.gossan.gosbilling.integracion.krill.mapper;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.threeten.bp.LocalDate;
import org.threeten.bp.format.DateTimeFormatter;

import es.gossan.it.krill.dto.CustomerDTO;
import es.gossan.it.krill.model.Context;
import es.gossan.it.krill.model.CpeModels;
import es.gossan.it.krill.model.CpeProfile;
import es.gossan.it.krill.model.CpeWithMetadata;
import es.gossan.it.krill.model.Customer;
import es.gossan.it.krill.model.PBX;
import es.gossan.it.krill.model.Pots;
import es.gossan.services.dto.krillws.CPEDTO;
import es.gossan.services.dto.krillws.CPEModelDTO;
import es.gossan.services.dto.krillws.CPEProfileDTO;
import es.gossan.services.dto.krillws.ContextDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.PBXDTO;
import es.gossan.services.dto.krillws.PotsDTO;

public enum KrillMapper {
    instance;

    public static Customer dtoToObject(CustomerDTO dto) throws NumberFormatException {
        Customer data = new Customer();

        if (dto == null) {
            return data;
        }

        data.setAddress(normalize(dto.getAddress()));
        data.setCity(normalize(dto.getCity()));
        data.setComment(normalize(dto.getComment()));
        data.setCountry(normalize(dto.getCountry()));
        data.setExternalId(normalize(dto.getExternal_id()));
        data.setName(normalize(dto.getName()));
        data.setSurname(normalize(dto.getSurname()));

        if (dto.getLatitude() != null) {
            data.setLatitude(BigDecimal.valueOf(Long.parseLong(dto.getLatitude())));
        }
        if (dto.getLongitude() != null) {
            data.setLongitude(BigDecimal.valueOf(Long.parseLong(dto.getLongitude())));
        }
        if (dto.getPostalcode() != null) {
            data.setPostalcode(Integer.parseInt(dto.getPostalcode()));
        }
        return data;
    }

    private static String normalize(String field) {
        if (StringUtils.isEmpty(field)) {
            field = null;
        } else {
            field = field.trim();
        }

        return field;
    }

    public static es.gossan.services.dto.krillws.CustomerDTO objectToDto(Customer obj) throws NumberFormatException {
        es.gossan.services.dto.krillws.CustomerDTO dto = new es.gossan.services.dto.krillws.CustomerDTO();

        if (obj == null) {
            return dto;
        }

        dto.setCreated(obj.getCreated().toString());
        dto.setUpdated(obj.getUpdated().toString());
        dto.setAddress(normalize(obj.getAddress()));
        dto.setCity(normalize(obj.getCity()));
        dto.setCountry(normalize(obj.getCountry()));
        dto.setComment(normalize(obj.getComment()));
        dto.setName(normalize(obj.getName()));
        dto.setSurname(normalize(obj.getSurname()));
        dto.setExternal_id(normalize(obj.getExternalId()));

        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }
        if (obj.getLatitude() != null) {
            dto.setLatitude(obj.getLatitude().toString());
        }
        if (obj.getLongitude() != null) {
            dto.setLongitude(obj.getLongitude().toString());
        }
        if (obj.getPostalcode() != null) {
            dto.setPostalcode(obj.getPostalcode().toString());
        }

        return dto;
    }

    public static PotsDTO objectToDto(Pots obj) {
        PotsDTO dto = new PotsDTO();

        if (obj == null) {
            return dto;
        }

        dto.setCli(normalize(obj.getCli()));
        dto.setCustom_digitmap(normalize(obj.getCustomDigitmap()));
        dto.setLabel(normalize(obj.getLabel()));
        dto.setLineid(normalize(obj.getLineid()));
        dto.setPassword(normalize(obj.getPassword()));
        dto.setUsername(normalize(obj.getUsername()));
        dto.setContextname(normalize(obj.getContextname()));

        if (obj.getContext() != null) {
            dto.setContext(obj.getContext().toString());
        }
        if (obj.getCpe() != null) {
            dto.setCpe(obj.getCpe().longValue());
        }
        if (obj.getDtmf() != null) {
            dto.setDtmf(obj.getDtmf().getValue());
        }
        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }
        if (obj.getOrder() != null) {
            dto.setOrder(obj.getOrder().longValue());
        }

        // Atributos sin relacion definida: //
        // (apuntados para consultar dudas antes de la integracion total)
        // -----------------------------------
        // dto.setActive(false); //
        // dto.setContextid(0L); //
        // dto.setCpeid(0L); //
        // dto.setCustomerid(0L); //
        // dto.setEcid(""); //
        // dto.setPbx(""); //
        // dto.setPbx_extension(false); //
        // dto.setPbxid(0L); //
        // dto.setVoicemail(false); //
        //
        // item.getRealm(); //
        // item.getUsername(); //
        // item.getVoicemailPassword(); //

        return dto;
    }

    public static Customer dtoToObject(es.gossan.services.dto.krillws.CustomerDTO dto) throws NumberFormatException {
        Customer obj = new Customer();

        if (dto == null) {
            return obj;
        }

        obj.setAddress(normalize(dto.getAddress()));
        obj.setCity(normalize(dto.getCity()));
        obj.setComment(normalize(dto.getComment()));
        obj.setCountry(normalize(dto.getCountry()));
        obj.setExternalId(normalize(dto.getExternal_id()));
        obj.setName(normalize(dto.getName()));
        obj.setSurname(normalize(dto.getSurname()));

        if (!StringUtils.isBlank(dto.getLatitude())) {
            obj.setLatitude(BigDecimal.valueOf(Float.parseFloat(dto.getLatitude().trim())).setScale(7, BigDecimal.ROUND_HALF_EVEN));
        }
        if (!StringUtils.isBlank(dto.getLongitude())) {
            obj.setLongitude(BigDecimal.valueOf(Float.parseFloat(dto.getLongitude().trim())).setScale(7, BigDecimal.ROUND_HALF_EVEN));
        }
        if (!StringUtils.isBlank(dto.getPostalcode())) {
            obj.setPostalcode(Integer.parseInt(dto.getPostalcode().trim()));
        }

        return obj;
    }

    public static CpeWithMetadata dtoToObject(KrillCPEDTO dto) {
        // Campos por revisar
        // data.setBridge(dto.getCpe().getBridge());
        // data.setDisableProvision(dto.getCpe().getDisableProvision());
        // data.setDisableReconfig(dto.getCpe().getDisableReconfig());
        // data.setExternalId(dto.getCpe().getExternalId());
        // data.setLanCidr(dto.getCpe().getLanCidr());
        // data.setMeVlan(dto.getCpe().getMeVlan());
        // data.setRemoteId(dto.getCpe().getRemoteId());
        // data.setVoipProfile(dto.getCpe().getVoipProfile());
        // data.setWanmac(dto.getCpe().getWanmac());
        // data.setWifiProfile(dto.getCpe().getWifiProfile());

        CpeWithMetadata obj = new CpeWithMetadata();

        if (dto == null || dto.getCpe() == null) {
            return obj;
        }

        CPEDTO cpedto = dto.getCpe();

        obj.setAccess(cpedto.isAccess());
        obj.setActive(cpedto.isActive());
        obj.setEnableNotifications(cpedto.isEnable_notifications());
        obj.setExternalVoip(cpedto.isExternal_voip());
        obj.setProbe(cpedto.isProbe());

        obj.setAddress(normalize(cpedto.getAddress()));
        obj.setCity(normalize(cpedto.getCity()));
        obj.setCountry(normalize(cpedto.getCountry()));
        obj.setDsn(normalize(cpedto.getDsn()));
        obj.setFixedAddress(normalize(cpedto.getFixed_address()));
        obj.setLatitude(normalize(cpedto.getLatitude()));
        obj.setLongitude(normalize(cpedto.getLongitude()));
        obj.setMac(normalize(cpedto.getMac()));
        obj.setModel(normalize(cpedto.getModel()));
        obj.setMtamac(normalize(cpedto.getMtamac()));
        obj.setNotes(normalize(cpedto.getNotes()));
        obj.setPppoePassword(normalize(cpedto.getPppoe_password()));
        obj.setPppoeUsername(normalize(cpedto.getPppoe_username()));
        obj.setSn(normalize(cpedto.getSn()));
        obj.setTopology(normalize(cpedto.getTopology()));
        obj.setTvProfile(normalize(cpedto.getTv_profile()));
        obj.setWifiPassword(normalize(cpedto.getWifi_password()));
        obj.setWifiSsid(normalize(cpedto.getWifi_ssid()));

        obj.setLineProfile(CpeWithMetadata.LineProfileEnum.fromValue(cpedto.getLine_profile()));

        if (cpedto.getPostalcode() != null) {
            obj.setPostalcode(Integer.parseInt(cpedto.getPostalcode()));
        }
        if (cpedto.getProfile() != null) {
            obj.setProfile(Integer.parseInt(cpedto.getProfile()));
        }
        if (cpedto.getExpiration_date() != null) {
            obj.setExpirationDate(LocalDate.ofEpochDay(cpedto.getExpiration_date().getTime()));
        }
        if (cpedto.getCustomer() != null) {
            obj.setCustomer(cpedto.getCustomer().intValue());
        }

        return obj;
    }

    public static Pots dtoToObject(PotsDTO dto) {
        // Campos por revisar
        // obj.setLanguage(Pots.LanguageEnum.fromValue(dto.getLanguage()));
        // obj.setVoicemailPassword(dto.getVoicemailPassword());

        Pots obj = new Pots();

        if (dto == null) {
            return obj;
        }

        obj.setPbxExtension(dto.isPbx_extension());
        obj.setVoicemail(dto.isVoicemail());

        obj.setCli(normalize(dto.getCli()));
        obj.setCustomDigitmap(normalize(dto.getCustom_digitmap()));
        obj.setLabel(normalize(dto.getLabel()));
        obj.setPassword(normalize(dto.getPassword()));
        obj.setUsername(normalize(dto.getUsername()));

        obj.setDtmf(Pots.DtmfEnum.fromValue(dto.getDtmf()));

        if (dto.getContext() != null) {
            obj.setContext(Integer.parseInt(dto.getContext().trim()));
        }
        if (dto.getCpe() != null) {
            obj.setCpe(dto.getCpe().intValue());
        }
        if (dto.getOrder() != null) {
            obj.setOrder(dto.getOrder().intValue());
        }

        return obj;
    }

    public static CPEDTO objectToDto(CpeWithMetadata obj) {

        // Campos pendientes
        // cpedto.setCustomerid(cpeWithMetadata.getCustomerid());
        // cpedto.setModelid(cpeWithMetadata.getModelid());
        // cpedto.setProfileid(cpeWithMetadata.getProfileid());

        CPEDTO dto = new CPEDTO();
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;

        if (obj == null) {
            return dto;
        }

        dto.setAccess(obj.isAccess());
        dto.setActive(obj.isActive());
        dto.setEnable_notifications(obj.isEnableNotifications());
        dto.setExternal_voip(obj.isExternalVoip());
        dto.setProbe(obj.isProbe());

        dto.setAddress(normalize(obj.getAddress()));
        dto.setCity(normalize(obj.getCity()));
        dto.setCountry(normalize(obj.getCountry()));
        dto.setDsn(normalize(obj.getDsn()));
        dto.setFixed_address(normalize(obj.getFixedAddress()));
        dto.setLatitude(normalize(obj.getLatitude()));
        dto.setLongitude(normalize(obj.getLongitude()));
        dto.setMac(normalize(obj.getMac()));
        dto.setModel(normalize(obj.getModel()));
        dto.setMtamac(normalize(obj.getMtamac()));
        dto.setNotes(normalize(obj.getNotes()));
        dto.setPppoe_password(normalize(obj.getPppoePassword()));
        dto.setPppoe_username(normalize(obj.getPppoeUsername()));
        dto.setSn(normalize(obj.getSn()));
        dto.setTech(normalize(obj.getTech()));
        dto.setTopology(normalize(obj.getTopology()));
        dto.setWifi_password(normalize(obj.getWifiPassword()));
        dto.setWifi_ssid(normalize(obj.getWifiSsid()));
        dto.setTv_profile(normalize(obj.getTvProfile()));
        dto.setAddress_profile(normalize(obj.getAddressProfile()));

        if (obj.getCreated() != null) {
            dto.setCreated(obj.getCreated().format(formatter));
        }
        if (obj.getCustomer() != null) {
            dto.setCustomer(obj.getCustomer().longValue());
        }
        if (obj.getExpirationDate() != null) {
            dto.setExpiration_date(new Date(new Timestamp(obj.getExpirationDate().toEpochDay()).getTime()));
        }
        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }
        if (obj.getLineProfile() != null) {
            dto.setLine_profile(obj.getLineProfile().getValue());
        }
        if (obj.getPostalcode() != null) {
            dto.setPostalcode(String.valueOf(obj.getPostalcode().intValue()));
        }
        if (obj.getProfile() != null) {
            dto.setProfile(String.valueOf(obj.getProfile().intValue()));
        }
        if (obj.getUpdated() != null) {
            dto.setUpdated(obj.getUpdated().format(formatter));
        }

        return dto;
    }

    public static CPEProfileDTO objectToDto(CpeProfile obj) {
        CPEProfileDTO dto = new CPEProfileDTO();

        if (obj == null) {
            return dto;
        }

        dto.setAccess(obj.isAccess());

        dto.setDownstream(normalize(obj.getDownstream()));
        dto.setLabel(normalize(obj.getLabel()));
        dto.setName(normalize(obj.getName()));
        dto.setUpstream(normalize(obj.getUpstream()));

        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }
        if (obj.getTech() != null) {
            dto.setTech(obj.getTech().getValue());
        }

        return dto;
    }

    public static ContextDTO objectToDto(Context obj) {
        ContextDTO dto = new ContextDTO();

        if (obj == null) {
            return dto;
        }

        dto.setName(normalize(obj.getName()));

        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }

        return dto;
    }

    public static PBXDTO objectToDto(PBX obj) {
        PBXDTO dto = new PBXDTO();

        if (obj == null) {
            return dto;
        }

        dto.setName(normalize(obj.getContextName()));

        if (obj.getId() != null) {
            dto.setId(obj.getId().longValue());
        }

        return dto;
    }

    public static CPEModelDTO objectToDto(CpeModels model) {
        CPEModelDTO dto = new CPEModelDTO();

        if (model == null) {
            return dto;
        }

        dto.setIs_router(model.isIsRouter());
        dto.setTr069(model.isTr069());

        dto.setCatv(model.getCatv());
        dto.setDocsis_version(model.getDocsisVersion());
        dto.setPots(model.getPots());

        dto.setId(normalize(model.getId()));
        dto.setLabel(normalize(model.getLabel()));
        dto.setTech(normalize(model.getTech()));
        dto.setVendor(normalize(model.getVendor()));

        return dto;
    }
}
