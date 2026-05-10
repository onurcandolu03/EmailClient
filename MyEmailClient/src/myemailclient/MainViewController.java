//@author Onur Can Dolu 22soft1011
package myemailclient;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import java.net.URL;
import java.util.ResourceBundle;

public class MainViewController implements Initializable {

    // Folder list on the left
    @FXML
    private ListView<String> folderList;

    // Mail table in the center
    @FXML
    private TableView<MailItem> mailTable;

    // Table columns
    @FXML
    private TableColumn<MailItem, String> senderColumn;

    @FXML
    private TableColumn<MailItem, String> subjectColumn;

    @FXML
    private TableColumn<MailItem, String> dateColumn;

    @FXML
    private TableColumn<MailItem, String> attachmentColumn;

    // Message preview area
    @FXML
    private TextArea mailPreview;

    // Host selector
    @FXML
    private ComboBox<String> hostCombo;

    // Folder data lists
    private ObservableList<MailItem> inboxItems;
    private ObservableList<MailItem> trialItems;
    private static ObservableList<MailItem> sentItems;

    // Static host combo reference
    private static ComboBox<String> hostComboStatic;

    // Initialize UI and sample data
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        // Setup folders
        folderList.getItems().addAll("INBOX", "Trial folder", "Sent Items");

        // Setup host combo
        hostCombo.getItems().addAll(
                "blabla.com",
                "mail.example.com",
                "school.edu"
        );
        hostCombo.getSelectionModel().selectFirst();
        hostComboStatic = hostCombo;

        // Bind table columns
        senderColumn.setCellValueFactory(c -> c.getValue().senderProperty());
        subjectColumn.setCellValueFactory(c -> c.getValue().subjectProperty());
        dateColumn.setCellValueFactory(c -> c.getValue().dateProperty());
        attachmentColumn.setCellValueFactory(c -> c.getValue().attachmentProperty());

        // INBOX sample mails
        inboxItems = FXCollections.observableArrayList(
                new MailItem("Giacomo Guilizzoni", "hello", "Mar 17",
                        "Hello, this is a test email from Giacomo.", "No"),
                new MailItem("Marco Botton", "greetings", "Mar 3",
                        "Hello, this is the second sample email from Marco.", "No")
        );

        // Trial folder sample mail
        trialItems = FXCollections.observableArrayList(
                new MailItem("Trial System", "Test message", "Apr 1",
                        "This is a sample email inside the Trial folder.", "No")
        );

        // Sent items sample mails
        sentItems = FXCollections.observableArrayList(
                new MailItem("You → Giacomo", "Re: hello", "Mar 18",
                        "Hello Giacomo, I received your email, thank you.", "No"),
                new MailItem("You → Marco", "Re: greetings", "Mar 4",
                        "Hi Marco, thank you for your reply.", "No")
        );

        // Handle folder selection
        folderList.getSelectionModel().selectedItemProperty().addListener((obs, oldFolder, newFolder) -> {
            if (newFolder != null) {
                showFolder(newFolder);
            }
        });

        // Select default folder
        folderList.getSelectionModel().selectFirst();
        showFolder("INBOX");

        // Display preview on row selection
        mailTable.getSelectionModel().selectedItemProperty().addListener((obs, oldMail, newMail) -> {
            if (newMail != null) {
                mailPreview.setText(newMail.getBody());
            } else {
                mailPreview.clear();
            }
        });

        // Clear selection and preview when clicking on empty space in the table
        mailTable.setRowFactory(tv -> {
            javafx.scene.control.TableRow<MailItem> row = new javafx.scene.control.TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    mailTable.getSelectionModel().clearSelection();
                    mailPreview.clear();
                }
            });
            return row;
        });
    }

    // Display mails for selected folder
    private void showFolder(String folderName) {
        mailPreview.clear();

        switch (folderName) {
            case "INBOX":
                mailTable.setItems(inboxItems);
                break;
            case "Trial folder":
                mailTable.setItems(trialItems);
                break;
            case "Sent Items":
                mailTable.setItems(sentItems);
                break;
            default:
                mailTable.setItems(FXCollections.observableArrayList());
        }
    }

    // Add new sent mail to Sent Items folder
    public static void addToSent(String to, String subject, String body) {
        if (sentItems != null) {
            sentItems.add(0,
                    new MailItem("You → " + to, subject, "Now", body, "No")
            );
        }
    }

    // Refresh current folder
    @FXML
    private void onRefresh() {
        String current = folderList.getSelectionModel().getSelectedItem();
        System.out.println("Refresh clicked - current folder: " + current);

        if (current != null) {
            showFolder(current);
        }
    }

    // Open compose window
    @FXML
    private void onCompose() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ComposeView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Compose New Message");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Compose window could not be loaded.");
        }
    }

    // Open reply window
    @FXML
    private void onReply() {
        MailItem selected = mailTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("No selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select an email before replying.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ComposeView.fxml"));
            Parent root = loader.load();

            ComposeViewController controller = loader.getController();
            controller.setReplyData(
                    selected.sender.get(),
                    "Re: " + selected.subject.get(),
                    selected.getBody()
            );

            Stage stage = new Stage();
            stage.setTitle("Reply");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Reply window could not be loaded.");
        }
    }

    // Open reply copy window (with CC)
    @FXML
    private void onReplyCopy() {
        MailItem selected = mailTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select an email before using Reply Copy.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ComposeView.fxml"));
            Parent root = loader.load();

            ComposeViewController controller = loader.getController();
            controller.setReplyCopyData(
                    selected.sender.get(),
                    "",
                    "Re: " + selected.subject.get(),
                    selected.getBody()
            );

            Stage stage = new Stage();
            stage.setTitle("Reply Copy");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Reply Copy window could not be loaded.");
        }
    }

    // Open new host configuration window
    @FXML
    private void onNewHost() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("NewHostView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("New Host");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("New Host window could not be loaded.");
        }
    }

    // Add new host into the host combo box
    public static void addHost(String hostName) {
        if (hostComboStatic != null && hostName != null && !hostName.trim().isEmpty()) {
            hostComboStatic.getItems().add(hostName);
            hostComboStatic.getSelectionModel().select(hostName);
        }
    }

    // Show error message
    private void showError(String msg) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // Mail item model class
    public static class MailItem {

        private final StringProperty sender = new SimpleStringProperty();
        private final StringProperty subject = new SimpleStringProperty();
        private final StringProperty date = new SimpleStringProperty();
        private final StringProperty attachment = new SimpleStringProperty();
        private final String body;

        public MailItem(String sender, String subject, String date, String body, String attachment) {
            this.sender.set(sender);
            this.subject.set(subject);
            this.date.set(date);
            this.body = body;
            this.attachment.set(attachment);
        }

        public StringProperty senderProperty() {
            return sender;
        }

        public StringProperty subjectProperty() {
            return subject;
        }

        public StringProperty dateProperty() {
            return date;
        }

        public StringProperty attachmentProperty() {
            return attachment;
        }

        public String getBody() {
            return body;
        }
    }
}
