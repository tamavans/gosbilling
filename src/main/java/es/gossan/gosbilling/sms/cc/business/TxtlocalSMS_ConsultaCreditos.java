package es.gossan.gosbilling.sms.cc.business;

import java.util.Map;

public class TxtlocalSMS_ConsultaCreditos {
    private String status;
    private Map<String, Integer> balance;

    public final String getStatus() {
        return status;
    }

    public final Map<String, Integer> getBalance() {
        return balance;
    }

    public final void setStatus(String status) {
        this.status = status;
    }

    public final void setBalance(Map<String, Integer> balance) {
        this.balance = balance;
    }
}
