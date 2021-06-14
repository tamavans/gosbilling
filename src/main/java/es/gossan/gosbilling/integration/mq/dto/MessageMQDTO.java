package es.gossan.gosbilling.integration.mq.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class MessageMQDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 7499741062472525585L;

    private String message;
    private Date dateIn;
    private Date dateEx;
    private StatusMessageMQ status;
    private String statusDetail;

    private QueueMQDTO queue;

    public MessageMQDTO() {
        this(null, null);
    }

    public MessageMQDTO(String message, QueueMQDTO queue) {
        this.message = message;
        this.queue = queue;
    }

    public MessageMQDTO(String message, QueueMQDTO queue, Date dateEx) {
        this.message = message;
        this.queue = queue;
        this.dateEx = dateEx;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getDateIn() {
        return dateIn;
    }

    public void setDateIn(Date dateIn) {
        this.dateIn = dateIn;
    }

    public Date getDateEx() {
        return dateEx;
    }

    public void setDateEx(Date dateEx) {
        this.dateEx = dateEx;
    }

    public StatusMessageMQ getStatus() {
        return status;
    }

    public void setStatus(StatusMessageMQ status) {
        this.status = status;
    }

    public String getStatusDetail() {
        return statusDetail;
    }

    public void setStatusDetail(String statusDetail) {
        this.statusDetail = statusDetail;
    }

    public QueueMQDTO getQueue() {
        return queue;
    }

    public void setQueue(QueueMQDTO queue) {
        this.queue = queue;
    }

}
