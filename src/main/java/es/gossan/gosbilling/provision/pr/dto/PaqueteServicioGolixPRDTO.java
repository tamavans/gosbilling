package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

public class PaqueteServicioGolixPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5444999725986639035L;

    private PaquetesMKDTO paquete;
    private ServiciosMKDTO servicio;
    private String template;
    private Integer voip;
    private Integer iptv;
    private Integer catv;
    private Integer custom1;
    private Integer custom2;
    private Integer custom3;

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public ServiciosMKDTO getServicio() {
        return servicio;
    }

    public void setServicio(ServiciosMKDTO servicio) {
        this.servicio = servicio;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public Integer getVoip() {
        return voip;
    }

    public void setVoip(Integer voip) {
        this.voip = voip;
    }

    public Integer getIptv() {
        return iptv;
    }

    public void setIptv(Integer iptv) {
        this.iptv = iptv;
    }

    public Integer getCatv() {
        return catv;
    }

    public void setCatv(Integer catv) {
        this.catv = catv;
    }

    public Integer getCustom1() {
        return custom1;
    }

    public void setCustom1(Integer custom1) {
        this.custom1 = custom1;
    }

    public Integer getCustom2() {
        return custom2;
    }

    public void setCustom2(Integer custom2) {
        this.custom2 = custom2;
    }

    public Integer getCustom3() {
        return custom3;
    }

    public void setCustom3(Integer custom3) {
        this.custom3 = custom3;
    }

    public boolean getbVoip() {
        return voip != null && voip.intValue() == 1;
    }

    public void setbVoip(boolean voip) {
        this.voip = Boolean.TRUE.equals(voip) ? 1 : 0;
    }

    public boolean getbIptv() {
        return iptv != null && iptv.intValue() == 1;
    }

    public void setbIptv(boolean iptv) {
        this.iptv = Boolean.TRUE.equals(iptv) ? 1 : 0;
    }

    public boolean getbCatv() {
        return catv != null && catv.intValue() == 1;
    }

    public void setbCatv(boolean catv) {
        this.catv = Boolean.TRUE.equals(catv) ? 1 : 0;
    }

    public boolean getbCustom1() {
        return custom1 != null && custom1.intValue() == 1;
    }

    public void setbCustom1(boolean custom1) {
        this.custom1 = Boolean.TRUE.equals(custom1) ? 1 : 0;
    }

    public boolean getbCustom2() {
        return custom2 != null && custom2.intValue() == 1;
    }

    public void setbCustom2(boolean custom2) {
        this.custom1 = Boolean.TRUE.equals(custom2) ? 1 : 0;
    }

    public boolean getbCustom3() {
        return custom3 != null && custom3.intValue() == 1;
    }

    public void setbCustom3(boolean custom3) {
        this.custom3 = Boolean.TRUE.equals(custom3) ? 1 : 0;
    }
}