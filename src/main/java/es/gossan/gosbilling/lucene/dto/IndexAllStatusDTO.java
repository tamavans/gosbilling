package es.gossan.gosbilling.lucene.dto;

import java.io.Serializable;
import java.util.Date;

public class IndexAllStatusDTO implements Serializable {

    private static final long serialVersionUID = 6676498476013347577L;

    /**
     * Indica si está activo el proceso de indexación total
     */
    private boolean running;
    /**
     * Fecha inicial del proceso de indexación total
     */
    private Date endDate;
    /**
     * Fecha final del proceso de indexación total
     */
    private Date startDate;
    /**
     * Porcentaje realizado del proceso de indexación total
     */
    private float processPercentage;

    public IndexAllStatusDTO() {
        running = false;
        endDate = null;
        startDate = null;
        processPercentage = 0;
    }

    public IndexAllStatusDTO(IndexAllStatusDTO indexAllStatus) {
        running = indexAllStatus.isRunning();
        endDate = indexAllStatus.getEndDate();
        startDate = indexAllStatus.getStartDate();
        processPercentage = indexAllStatus.getProcessPercentage();
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public float getProcessPercentage() {
        return processPercentage;
    }

    public void setProcessPercentage(float processPercentage) {
        this.processPercentage = processPercentage;
    }
}
