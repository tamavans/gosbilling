package es.gossan.gosbilling.integration.mq.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class QueueMQDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2508396793239468199L;

    private Long latency;
    private List<ListenerMQDTO> listeners;

    public QueueMQDTO() {
        this(null);
    }

    public QueueMQDTO(Long id) {
        super.setId(id);
    }

    public Long getLatency() {
        return latency;
    }

    public void setLatency(Long latency) {
        this.latency = latency;
    }

    public List<ListenerMQDTO> getListeners() {
        return listeners;
    }

    public void setListeners(List<ListenerMQDTO> listeners) {
        this.listeners = listeners;
    }

}
