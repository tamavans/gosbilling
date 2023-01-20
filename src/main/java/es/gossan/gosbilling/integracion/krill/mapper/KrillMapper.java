package es.gossan.gosbilling.integracion.krill.mapper;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import org.threeten.bp.LocalDate;
import org.threeten.bp.format.DateTimeFormatter;

import es.gossan.krill.dto.CustomerDTO;
import es.gossan.krill.model.Context;
import es.gossan.krill.model.CpeModel;
import es.gossan.krill.model.CpeProfile;
import es.gossan.krill.model.CpeWithMetadata;
import es.gossan.krill.model.Customer;
import es.gossan.krill.model.PBX;
import es.gossan.krill.model.Pots;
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

        data.setAddress(dto.getAddress());
        data.setCity(dto.getCity());
        data.setComment(dto.getComment());
        data.setCountry(dto.getCountry());
        data.setExternalId(dto.getExternal_id());
        data.setName(dto.getName());
        data.setSurname(dto.getSurname());
        data.setLatitude(BigDecimal.valueOf(Long.valueOf(dto.getLatitude())));
        data.setLongitude(BigDecimal.valueOf(Long.valueOf(dto.getLongitude())));
        data.setPostalcode(Integer.valueOf(dto.getPostalcode()));

        return data;
    }

    public static es.gossan.services.dto.krillws.CustomerDTO objectToDto(Customer obj) throws NumberFormatException {
        es.gossan.services.dto.krillws.CustomerDTO dto = new es.gossan.services.dto.krillws.CustomerDTO();

        if (obj == null) {
            return dto;
        }

        dto.setCreated(obj.getCreated().toString());
        dto.setUpdated(obj.getUpdated().toString());
        dto.setAddress(obj.getAddress());
        dto.setCity(obj.getCity());
        dto.setCountry(obj.getCountry());
        dto.setComment(obj.getComment());

        dto.setName(obj.getName());
        dto.setSurname(obj.getSurname());

        dto.setId(Long.valueOf(obj.getId()));
        dto.setExternal_id(obj.getExternalId());

        if (obj.getLatitude() != null) {
            dto.setLatitude(String.valueOf(obj.getLatitude().longValue()));
        }

        if (obj.getLongitude() != null) {
            dto.setLongitude(String.valueOf(obj.getLongitude().longValue()));
        }

        if (obj.getPostalcode() != null) {
            dto.setPostalcode(String.valueOf(obj.getPostalcode().intValue()));
        }
        return dto;
    }

    public static PotsDTO objectToDto(Pots item) {
        PotsDTO dto = new PotsDTO();

        dto.setCli(item.getCli());

        if (item.getContext() != null) {
            dto.setContext(String.valueOf(item.getContext().intValue()));
        }

        dto.setContextname(item.getContextname());
        dto.setCpe(Long.valueOf(item.getCpe()));
        dto.setCustom_digitmap(item.getCustomDigitmap());

        if (item.getDtmf() != null) {
            dto.setDtmf(item.getDtmf().getValue());
        }

        dto.setId(Long.valueOf(item.getId()));
        dto.setLabel(item.getLabel());
        dto.setLineid(item.getLineid());
        dto.setOrder(Long.valueOf(item.getOrder()));
        dto.setPassword(item.getPassword());
        dto.setUsername(item.getUsername());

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

        obj.setAddress(dto.getAddress());
        obj.setCity(dto.getCity());
        obj.setComment(dto.getComment());
        obj.setCountry(dto.getCountry());
        obj.setExternalId(dto.getExternal_id());
        obj.setName(dto.getName());
        obj.setSurname(dto.getSurname());

        obj.setLatitude(BigDecimal.valueOf(Long.valueOf(dto.getLatitude())));
        obj.setLongitude(BigDecimal.valueOf(Long.valueOf(dto.getLongitude())));
        obj.setPostalcode(Integer.valueOf(dto.getPostalcode()));

        return obj;
    }

    public static CpeWithMetadata dtoToObject(KrillCPEDTO dto) {
        CpeWithMetadata data = new CpeWithMetadata();

        if (dto == null) {
            return data;
        }

        data.setAccess(dto.getCpe().isAccess());
        data.setActive(dto.getCpe().isActive());
        data.setAddress(dto.getCpe().getAddress());
        // data.setBridge(dto.getCpe().getBridge());
        data.setCity(dto.getCpe().getCity());
        data.setCountry(dto.getCpe().getCountry());

        if (dto.getCpe().getCustomer() != null) {
            data.setCustomer(Integer.valueOf(dto.getCpe().getCustomer().intValue()));
        }

        // data.setDisableProvision(dto.getCpe().getDisableProvision());
        // data.setDisableReconfig(dto.getCpe().getDisableReconfig());
        data.setDsn(dto.getCpe().getDsn());
        data.setEnableNotifications(dto.getCpe().isEnable_notifications());

        if (dto.getCpe().getExpiration_date() != null) {
            data.setExpirationDate(LocalDate.ofEpochDay(dto.getCpe().getExpiration_date().getTime()));
        }

        // data.setExternalId(dto.getCpe().getExternalId());
        data.setExternalVoip(dto.getCpe().isExternal_voip());
        data.setFixedAddress(dto.getCpe().getFixed_address());
        // data.setLanCidr(dto.getCpe().getLanCidr());
        data.setLatitude(dto.getCpe().getLatitude());
        data.setLineProfile(CpeWithMetadata.LineProfileEnum.fromValue(dto.getCpe().getLine_profile()));
        data.setLongitude(dto.getCpe().getLongitude());
        data.setMac(dto.getCpe().getMac());
        // data.setMeVlan(dto.getCpe().getMeVlan());
        data.setModel(dto.getCpe().getModel());
        data.setMtamac(dto.getCpe().getMtamac());
        data.setNotes(dto.getCpe().getNotes());
        data.setPostalcode(Integer.parseInt(dto.getCpe().getPostalcode()));
        data.setPppoePassword(dto.getCpe().getPppoe_password());
        data.setPppoeUsername(dto.getCpe().getPppoe_username());
        data.setProbe(dto.getCpe().isProbe());
        data.setProfile(Integer.parseInt(dto.getCpe().getProfile()));
        // data.setRemoteId(dto.getCpe().getRemoteId());
        data.setSn(dto.getCpe().getSn());
        data.setTopology(dto.getCpe().getTopology());
        data.setTvProfile(CpeWithMetadata.TvProfileEnum.valueOf(dto.getCpe().getTv_profile()));
        // data.setVoipProfile(dto.getCpe().getVoipProfile());
        // data.setWanmac(dto.getCpe().getWanmac());
        data.setWifiPassword(dto.getCpe().getWifi_password());
        // data.setWifiProfile(dto.getCpe().getWifiProfile());
        data.setWifiSsid(dto.getCpe().getWifi_ssid());

        return data;
    }

    public static Pots dtoToObject(PotsDTO dto) {
        Pots obj = new Pots();

        if (dto == null) {
            return obj;
        }

        obj.setCli(dto.getCli());
        obj.setContext(Integer.parseInt(dto.getContext()));

        if (dto.getCpe() != null) {
            obj.setCpe(Integer.valueOf(dto.getCpe().intValue()));
        }

        obj.setCustomDigitmap(dto.getCustom_digitmap());
        obj.setDtmf(Pots.DtmfEnum.valueOf(dto.getDtmf()));
        obj.setLabel(dto.getLabel());
        // obj.setLanguage(Pots.LanguageEnum.fromValue(dto.getLanguage()));

        if (dto.getOrder() != null) {
            obj.setOrder(Integer.valueOf(dto.getOrder().intValue()));
        }

        obj.setPassword(dto.getPassword());
        obj.setPbxExtension(dto.isPbx_extension());
        obj.setUsername(dto.getUsername());
        obj.setVoicemail(dto.isVoicemail());
        // obj.setVoicemailPassword(dto.getVoicemailPassword());

        return obj;
    }

    public static CPEDTO objectToDto(CpeWithMetadata obj) {
        CPEDTO dto = new CPEDTO();
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;

        if (obj == null) {
            return dto;
        }

        dto.setAccess(obj.isAccess());
        dto.setActive(obj.isActive());
        dto.setAddress(obj.getAddress());

        if (obj.getAddressProfile() != null) {
            dto.setAddress_profile(obj.getAddressProfile().getValue());
        }

        dto.setCity(obj.getCity());
        dto.setCountry(obj.getCountry());
        dto.setCreated(obj.getCreated().format(formatter));

        if (obj.getCustomer() != null) {
            dto.setCustomer(Long.valueOf(obj.getCustomer().longValue()));
        }

        // cpedto.setCustomerid(cpeWithMetadata.getCustomerid());
        dto.setDsn(obj.getDsn());
        dto.setEnable_notifications(obj.isEnableNotifications());

        if (obj.getExpirationDate() != null) {
            dto.setExpiration_date(new Date(new Timestamp(obj.getExpirationDate().toEpochDay()).getTime()));
        }

        dto.setExternal_voip(obj.isExternalVoip());
        dto.setFixed_address(obj.getFixedAddress());

        if (obj.getId() != null) {
            dto.setId(Long.valueOf(obj.getId().longValue()));
        }

        dto.setLatitude(obj.getLatitude());

        if (obj.getLineProfile() != null) {
            dto.setLine_profile(obj.getLineProfile().getValue());
        }

        dto.setLongitude(obj.getLongitude());
        dto.setMac(obj.getMac());
        dto.setModel(obj.getModel());
        // cpedto.setModelid(cpeWithMetadata.getModelid());
        dto.setMtamac(obj.getMtamac());
        dto.setNotes(obj.getNotes());

        if (obj.getPostalcode() != null) {
            dto.setPostalcode(String.valueOf(obj.getPostalcode().intValue()));
        }

        dto.setPppoe_password(obj.getPppoePassword());
        dto.setPppoe_username(obj.getPppoeUsername());
        dto.setProbe(obj.isProbe());

        if (obj.getProfile() != null) {
            dto.setProfile(String.valueOf(obj.getProfile().intValue()));
        }

        // cpedto.setProfileid(cpeWithMetadata.getProfileid());
        dto.setSn(obj.getSn());
        dto.setTech(obj.getTech());
        dto.setTopology(obj.getTopology());

        if (obj.getTvProfile() != null) {
            dto.setTv_profile(obj.getTvProfile().getValue());
        }

        if (obj.getUpdated() != null) {
            dto.setUpdated(obj.getUpdated().format(formatter));
        }

        dto.setWifi_password(obj.getWifiPassword());
        dto.setWifi_ssid(obj.getWifiSsid());

        return dto;
    }

    public static CPEProfileDTO objectToDto(CpeProfile obj) {
        CPEProfileDTO dto = new CPEProfileDTO();

        if (obj == null) {
            return dto;
        }

        dto.setAccess(obj.isAccess());
        dto.setDownstream(obj.getDownstream());

        if (obj.getId() != null) {
            dto.setId(Long.valueOf(obj.getId().longValue()));
        }

        dto.setLabel(obj.getLabel());
        dto.setName(obj.getName());

        if (obj.getTech() != null) {
            dto.setTech(obj.getTech().getValue());
        }

        dto.setUpstream(obj.getUpstream());

        return dto;
    }

    public static ContextDTO objectToDto(Context obj) {
        ContextDTO dto = new ContextDTO();

        if (obj == null) {
            return dto;
        }

        if (obj.getId() != null) {
            dto.setId(Long.valueOf(obj.getId().longValue()));
        }

        dto.setName(obj.getName());

        return dto;
    }

    public static PBXDTO objectToDto(PBX obj) {
        PBXDTO dto = new PBXDTO();

        if (obj == null) {
            return dto;
        }

        if (obj.getId() != null) {
            dto.setId(Long.valueOf(obj.getId().longValue()));
        }

        dto.setName(obj.getContextName());

        return dto;
    }

    public static CPEModelDTO objectToDto(CpeModel model) {
        CPEModelDTO dto = new CPEModelDTO();

        if (model == null) {
            return dto;
        }

        dto.setCatv(model.getCatv());
        dto.setDocsis_version(model.getDocsisVersion());
        dto.setId(model.getId());
        dto.setIs_router(model.isIsRouter());
        dto.setLabel(model.getLabel());
        dto.setPots(model.getPots());
        dto.setTech(model.getTech());
        dto.setTr069(model.isTr069());
        dto.setVendor(model.getVendor());

        return dto;
    }
}
