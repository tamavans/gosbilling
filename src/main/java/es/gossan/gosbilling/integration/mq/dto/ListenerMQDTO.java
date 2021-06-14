package es.gossan.gosbilling.integration.mq.dto;

import es.gossan.core.dto.BasicDTO;

public class ListenerMQDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3775014600724103115L;

    public ListenerMQDTO() {
    }

    public ListenerMQDTO(QueueMQDTO queue) {
        this.queue = queue;
    }

    private Integer priority;

    private QueueMQDTO queue;

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public QueueMQDTO getQueue() {
        return queue;
    }

    public void setQueue(QueueMQDTO queue) {
        this.queue = queue;
    }

}
