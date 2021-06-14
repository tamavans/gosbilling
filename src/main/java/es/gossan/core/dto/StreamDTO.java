package es.gossan.core.dto;

import java.io.Serializable;

public class StreamDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -5755182285963921657L;
    private byte[] stream;
    private String contentType;
    private String name;

    public StreamDTO() {
    }

    public StreamDTO(byte[] stream, String name) {
        this.stream = stream;
        this.name = name;
    }

    public StreamDTO(byte[] stream, String contentType, String name) {
        super();
        this.stream = stream;
        this.contentType = contentType;
        this.name = name;
    }

    public byte[] getStream() {
        return stream;
    }

    public void setStream(byte[] stream) {
        this.stream = stream;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
