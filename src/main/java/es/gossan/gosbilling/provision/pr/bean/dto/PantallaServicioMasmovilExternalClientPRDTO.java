package es.gossan.gosbilling.provision.pr.bean.dto;

import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPRDTO;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPackageTypeEnum;

public class PantallaServicioMasmovilExternalClientPRDTO extends ServicioMasmovilExternalClientPRDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -5368663709002216979L;

    private String txtPaquete;
    private String txtServicio;
    private String txtPackage;
    private String txtPackageType;

    public PantallaServicioMasmovilExternalClientPRDTO() {
    }

    public PantallaServicioMasmovilExternalClientPRDTO(Long codPaquete, Long codServicio, String packageId, String txtPaquete, String txtServicio,
            String txtPackage, ServicioMasmovilExternalClientPackageTypeEnum packageType, String txtPackageType, Long id) {
        super(codPaquete, codServicio, packageId, packageType);

        this.setId(id);
        this.txtPaquete = txtPaquete;
        this.txtServicio = txtServicio;
        this.txtPackage = txtPackage;
        this.txtPackageType = txtPackageType;
    }

    public String getTxtPaquete() {
        return txtPaquete;
    }

    public void setTxtPaquete(String txtPaquete) {
        this.txtPaquete = txtPaquete;
    }

    public String getTxtServicio() {
        return txtServicio;
    }

    public void setTxtServicio(String txtServicio) {
        this.txtServicio = txtServicio;
    }

    public String getTxtPackage() {
        return txtPackage;
    }

    public void setTxtPackage(String txtPackage) {
        this.txtPackage = txtPackage;
    }

    public String getTxtPackageType() {
        return txtPackageType;
    }

    public void setTxtPackageType(String txtPackageType) {
        this.txtPackageType = txtPackageType;
    }

}