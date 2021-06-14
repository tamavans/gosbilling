package es.gossan.gosbilling.sms.cc.business;

import java.util.Map;

public class TxtlocalSMS_EnviarSMS {
    private Boolean test_mode;
    private Integer balance;
    private Integer batch_id;
    private Integer cost;
    private Integer num_messages;
    private Map<String, Object> message;
    private String receipt_url;
    private String custom;
    private Map<String, Object> messages[];
    private String status;

    public final Boolean getTest_mode() {
        return test_mode;
    }

    public final Integer getBalance() {
        return balance;
    }

    public final Integer getBatch_id() {
        return batch_id;
    }

    public final Integer getCost() {
        return cost;
    }

    public final Integer getNum_messages() {
        return num_messages;
    }

    public final Map<String, Object> getMessage() {
        return message;
    }

    public final String getReceipt_url() {
        return receipt_url;
    }

    public final String getCustom() {
        return custom;
    }

    public final Map<String, Object>[] getMessages() {
        return messages;
    }

    public final String getStatus() {
        return status;
    }

    public final void setTest_mode(Boolean test_mode) {
        this.test_mode = test_mode;
    }

    public final void setBalance(Integer balance) {
        this.balance = balance;
    }

    public final void setBatch_id(Integer batch_id) {
        this.batch_id = batch_id;
    }

    public final void setCost(Integer cost) {
        this.cost = cost;
    }

    public final void setNum_messages(Integer num_messages) {
        this.num_messages = num_messages;
    }

    public final void setMessage(Map<String, Object> message) {
        this.message = message;
    }

    public final void setReceipt_url(String receipt_url) {
        this.receipt_url = receipt_url;
    }

    public final void setCustom(String custom) {
        this.custom = custom;
    }

    public final void setMessages(Map<String, Object>[] messages) {
        this.messages = messages;
    }

    public final void setStatus(String status) {
        this.status = status;
    }
}
