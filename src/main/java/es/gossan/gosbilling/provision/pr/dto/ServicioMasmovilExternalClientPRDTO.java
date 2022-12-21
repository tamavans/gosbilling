package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class ServicioMasmovilExternalClientPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 3963703254974862422L;

    private Long codPaquete;
    private Long codServicio;
    private String packageId;
    private ServicioMasmovilExternalClientPackageTypeEnum packageType;

    public ServicioMasmovilExternalClientPRDTO() {
    }

    public ServicioMasmovilExternalClientPRDTO(Long codPaquete, Long codServicio, String packageId) {
        this.codPaquete = codPaquete;
        this.codServicio = codServicio;
        this.packageId = packageId;
    }

    public ServicioMasmovilExternalClientPRDTO(Long codPaquete, Long codServicio, String packageId,
            ServicioMasmovilExternalClientPackageTypeEnum packageType) {
        this.codPaquete = codPaquete;
        this.codServicio = codServicio;
        this.packageId = packageId;
        this.packageType = packageType;
    }

    public Long getCodPaquete() {
        return codPaquete;
    }

    public void setCodPaquete(Long codPaquete) {
        this.codPaquete = codPaquete;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public ServicioMasmovilExternalClientPackageTypeEnum getPackageType() {
        return packageType;
    }

    public void setPackageType(ServicioMasmovilExternalClientPackageTypeEnum packageType) {
        this.packageType = packageType;
    }

    public Integer getIntPackageType() {
        if (packageType != null) {
            return packageType.value();
        }

        return null;
    }

    public void setIntPackageType(Integer intPackageType) {
        if (intPackageType != null) {
            packageType = ServicioMasmovilExternalClientPackageTypeEnum.fromValue(intPackageType);
        } else {
            packageType = null;
        }
    }
}
