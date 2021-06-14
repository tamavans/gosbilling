package es.gossan.gosbilling.abonado.cc.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;

public class AbonadosDescTarifCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -7733721713037639030L;

    private AbonadosCCDTO abonado;
    private PatDescuLlamMKRADTO descuento;

    public AbonadosDescTarifCCDTO() {
    }

    public AbonadosDescTarifCCDTO(AbonadosCCDTO abonado, PatDescuLlamMKRADTO descuento) {
        this.abonado = abonado;
        this.descuento = descuento;
    }

    @Override
    public boolean equals(Object obj) {
        AbonadosDescTarifCCDTO abdesc = null;
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }

        if (this.getClass() != obj.getClass()) {
            return false;
        }

        abdesc = this.getClass().cast(obj);
        if (this.abonado == abdesc.getAbonado()
                || (this.abonado != null && abdesc.getAbonado() != null && UtilsEnum.instance.equalsObject(this.abonado.getId(), abdesc.getAbonado()
                        .getId()))) {
            if (this.descuento == abdesc.getDescuento()
                    || (this.descuento != null && abdesc.getDescuento() != null && UtilsEnum.instance.equalsObject(this.descuento.getId(), abdesc
                            .getDescuento().getId()))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        // TODO Pendiente de implementar
        return super.hashCode();
    }

    /**
     * @return the abonado
     */
    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the descuento
     */
    public PatDescuLlamMKRADTO getDescuento() {
        return descuento;
    }

    /**
     * @param descuento
     *            the descuento to set
     */
    public void setDescuento(PatDescuLlamMKRADTO descuento) {
        this.descuento = descuento;
    }

}