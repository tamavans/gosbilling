package es.gossan.gosbilling.abonado.cc.dto.atenea;

import java.util.List;

public class AltaLinea {

    private Line line;
    private Long offerId;

    private List<Line> sharedLine;

    public Line getLine() {
        return line;
    }

    public void setLine(Line line) {
        this.line = line;
    }

    public List<Line> getSharedLine() {
        return sharedLine;
    }

    public void setSharedLine(List<Line> sharedLine) {
        this.sharedLine = sharedLine;
    }

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

}
