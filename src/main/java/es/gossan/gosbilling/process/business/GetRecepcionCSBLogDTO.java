package es.gossan.gosbilling.process.business;

import java.io.Serializable;

public class GetRecepcionCSBLogDTO implements Serializable {

    private static final long serialVersionUID = 2478290261891233285L;

    private String fileName;
    private String errorName;
    private String errorCode;
    private String errorDetail;

    public GetRecepcionCSBLogDTO(String fileName, String errorName, String errorCode, String errorDetail) {
        super();
        this.fileName = fileName;
        this.errorName = errorName;
        this.errorCode = errorCode;
        this.errorDetail = errorDetail;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getErrorName() {
        return errorName;
    }

    public void setErrorName(String errorName) {
        this.errorName = errorName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }

}
