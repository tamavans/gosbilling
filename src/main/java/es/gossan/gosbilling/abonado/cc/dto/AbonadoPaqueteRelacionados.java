package es.gossan.gosbilling.abonado.cc.dto;

import java.util.List;

public class AbonadoPaqueteRelacionados {

    private Long codAbonado;
    private String txtTerminal;
    private Long packageId;
    private List<Long> relPackagesId;
    private Long productId;

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public String getTxtTerminal() {
        return txtTerminal;
    }

    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public List<Long> getRelPackagesId() {
        return relPackagesId;
    }

    public void setRelPackagesId(List<Long> relPackagesId) {
        this.relPackagesId = relPackagesId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

}
