//@author Onur Can Dolu 22soft1011
package myemailclient;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class NewHostViewController implements Initializable {

    @FXML
    private RadioButton imapRadio;

    @FXML
    private RadioButton pop3Radio;

    @FXML
    private ToggleGroup protocolGroup;

    @FXML
    private TextField receivePortField;

    @FXML
    private TextField receiveHostField;

    @FXML
    private TextField sendPortField;

    @FXML
    private TextField sendHostField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Create toggle group and assign radio buttons
        protocolGroup = new ToggleGroup();
        imapRadio.setToggleGroup(protocolGroup);
        pop3Radio.setToggleGroup(protocolGroup);

        // Select IMAP by default
        imapRadio.setSelected(true);
    }

    // Save button handler
    @FXML
    private void onSave() {
        String protocol = ((RadioButton) protocolGroup.getSelectedToggle()).getText();
        String recvPort = receivePortField.getText();
        String recvHost = receiveHostField.getText();
        String sendPort = sendPortField.getText();
        String sendHost = sendHostField.getText();
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (recvHost.isEmpty() || sendHost.isEmpty() || username.isEmpty()) {
            showError("Please fill at least host and username fields.");
            return;
        }

        System.out.println("=== NEW HOST CONFIG ===");
        System.out.println("Protocol: " + protocol);
        System.out.println("Receive: " + recvHost + ":" + recvPort);
        System.out.println("Send   : " + sendHost + ":" + sendPort);
        System.out.println("User   : " + username);
        System.out.println("Pass   : " + password);

        // Add new host to main view host combo box
        MainViewController.addHost(recvHost);

        closeWindow();
    }

    // Cancel button handler
    @FXML
    private void onCancel() {
        closeWindow();
    }

    // Close this window
    private void closeWindow() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    // Show error alert
    private void showError(String msg) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Invalid host configuration");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
