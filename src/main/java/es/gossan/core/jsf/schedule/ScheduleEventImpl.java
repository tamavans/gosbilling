package es.gossan.core.jsf.schedule;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import org.primefaces.model.ScheduleDisplayMode;
import org.primefaces.model.ScheduleEvent;

public class ScheduleEventImpl implements ScheduleEvent<Object> {

    private String id;
    private String title;
    private Object data;
    private boolean allDay;
    private LocalDateTime endDate;
    private LocalDateTime startDate;
    private String styleClass;
    private boolean editable;

    public ScheduleEventImpl() {
    }

    public ScheduleEventImpl(String title, Object data, LocalDateTime startDate, LocalDateTime endDate, boolean editable) {
        this.title = title;
        this.data = data;
        this.startDate = startDate;
        this.endDate = endDate;
        this.editable = editable;
    }

    /**
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * @param id
     *            the id to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * @param title
     *            the title to set
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * @return the data
     */
    public Object getData() {
        return data;
    }

    /**
     * @param data
     *            the data to set
     */
    public void setData(Object data) {
        this.data = data;
    }

    /**
     * @return the allDay
     */
    public boolean isAllDay() {
        return allDay;
    }

    /**
     * @param allDay
     *            the allDay to set
     */
    public void setAllDay(boolean allDay) {
        this.allDay = allDay;
    }

    /**
     * @return the endDate
     */
    public LocalDateTime getEndDate() {
        return endDate;
    }

    /**
     * @param endDate
     *            the endDate to set
     */
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    /**
     * @return the startDate
     */
    public LocalDateTime getStartDate() {
        return startDate;
    }

    /**
     * @param startDate
     *            the startDate to set
     */
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    /**
     * @return the styleClass
     */
    public String getStyleClass() {
        return styleClass;
    }

    /**
     * @param styleClass
     *            the styleClass to set
     */
    public void setStyleClass(String styleClass) {
        this.styleClass = styleClass;
    }

    /**
     * @return the editable
     */
    public boolean isEditable() {
        return editable;
    }

    /**
     * @param editable
     *            the editable to set
     */
    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public String getDescription() {
        return "";
    }

    @Override
    public String getUrl() {
        return null;
    }

    @Override
    public Map<String, Object> getDynamicProperties() {
        return Collections.emptyMap();
    }

    @Override
    public String getGroupId() {
        return null;
    }

    @Override
    public boolean isOverlapAllowed() {
        return false;
    }

    @Override
    public ScheduleDisplayMode getDisplay() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String getBackgroundColor() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String getBorderColor() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String getTextColor() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Boolean isDraggable() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Boolean isResizable() {
        // TODO Auto-generated method stub
        return null;
    }

}
