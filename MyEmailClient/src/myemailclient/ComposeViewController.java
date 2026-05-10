//@author Onur Can Dolu 22soft1011
package myemailclient;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.net.URL;
import java.util.ResourceBundle;

public class ComposeViewController implements Initializable {

    // Recipient field
    @FXML
    private TextField toField;

    // CC field
    @FXML
    private TextField ccField;

    // Subject field
    @FXML
    private TextField subjectField;

    // Message body area
    @FXML
    private TextArea bodyArea;

    // Send button
    @FXML
    private Button sendButton;

    // Cancel button
    @FXML
    private Button cancelButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // No special initialization needed
    }

    // Handle Send button click
    @FXML
    private void onSend() {
        String to = toField.getText();
        String subject = subjectField.getText();
        String body = bodyArea.getText();
        String cc = ccField.getText();

        // Basic validation for required fields
        if (to == null || to.trim().isEmpty() || subject == null || subject.trim().isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Validation");
            alert.setHeaderText(null);
            alert.setContentText("To and Subject fields cannot be empty.");
            alert.showAndWait();
            return;
        }

        System.out.println("=== NEW / REPLY MESSAGE ===");
        System.out.println("To: " + to);
        System.out.println("CC: " + cc);
        System.out.println("Subject: " + subject);
        System.out.println("Body:\n" + body);

        // Add this message to Sent Items
        MainViewController.addToSent(to, subject, body);

        closeWindow();
    }

    // Handle Cancel button click
    @FXML
    private void onCancel() {
        closeWindow();
    }

    // Pre-fill fields for a simple reply
    public void setReplyData(String to, String subject, String originalBody) {
        toField.setText(to);
        subjectField.setText(subject);
        bodyArea.setText("\n\n--- Original Message ---\n" + originalBody);
    }

    // Pre-fill fields for a reply with CC
    public void setReplyCopyData(String to, String cc, String subject, String originalBody) {
        toField.setText(to);
        ccField.setText(cc);
        subjectField.setText(subject);
        bodyArea.setText("\n\n--- Original Message ---\n" + originalBody);
    }

    // Close the compose window
    private void closeWindow() {
        Stage stage = (Stage) sendButton.getScene().getWindow();
        stage.close();
    }
}
