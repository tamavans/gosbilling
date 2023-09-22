package es.gossan.gosbilling.process.business;

import java.io.Serializable;

public class GetRecepcionCSBLogDTO implements Serializable {

    private static final long serialVersionUID = 2478290261891233285L;

    private String fileName;
    private String customer;
    private String code;
    private String errorDetail;

    public GetRecepcionCSBLogDTO(String fileName, String customer, String code, String errorDetail) {
        super();
        this.fileName = fileName;
        this.customer = customer;
        this.code = code;
        this.errorDetail = errorDetail;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }

}
