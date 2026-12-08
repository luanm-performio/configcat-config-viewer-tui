package dev.luan.configcat;

import java.util.Optional;

public class AlertState {

    private Alert currentAlert;

    public AlertState() {
    }

    public void setAlert(Alert alert) {
        this.currentAlert = alert;
    }

    public Optional<Alert> getAlert() {
        return Optional.ofNullable(currentAlert);
    }

    public void dismiss() {
        currentAlert = null;
    }

}
