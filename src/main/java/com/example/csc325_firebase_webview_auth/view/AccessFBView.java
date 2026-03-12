package com.example.csc325_firebase_webview_auth.view;

/*
 * Original Author: MoaathAlrajab
 * Modified By: Jayden
 * Modifications:
 *   - Added TableView to replace TextArea output (Requirement 5)
 *   - Added menu handlers: Sign Out, Exit, About (Requirement 4)
 *   - Added profile picture upload to Firebase Storage (Requirement 6)
 *   - Added status bar label updates
 */

import com.example.csc325_firebase_webview_auth.model.Person;
import com.example.csc325_firebase_webview_auth.viewmodel.AccessDataViewModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.google.firebase.cloud.StorageClient;
import java.io.*;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

public class AccessFBView {

    @FXML private TextField nameField;
    @FXML private TextField majorField;
    @FXML private TextField ageField;
    @FXML private Button writeButton;
    @FXML private Button readButton;

    // ADDED: TableView replaces TextArea
    @FXML private TableView<Person> tableView;
    @FXML private TableColumn<Person, String> nameColumn;
    @FXML private TableColumn<Person, String> majorColumn;
    @FXML private TableColumn<Person, Integer> ageColumn;
    @FXML private Label statusLabel;
    @FXML private Label profileLabel;

    private boolean key;
    private ObservableList<Person> listOfUsers = FXCollections.observableArrayList();
    private Person person;

    public ObservableList<Person> getListOfUsers() {
        return listOfUsers;
    }
    @FXML
    void initialize() {
        AccessDataViewModel accessDataViewModel = new AccessDataViewModel();
        nameField.textProperty().bindBidirectional(accessDataViewModel.userNameProperty());
        majorField.textProperty().bindBidirectional(accessDataViewModel.userMajorProperty());
        writeButton.disableProperty().bind(accessDataViewModel.isWritePossibleProperty().not());

        // ADDED: wire TableView columns to Person properties
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        majorColumn.setCellValueFactory(new PropertyValueFactory<>("major"));
        ageColumn.setCellValueFactory(new PropertyValueFactory<>("age"));
        tableView.setItems(listOfUsers);
    }

    @FXML
    private void addRecord(ActionEvent event) {
        addData();
    }

    @FXML
    private void readRecord(ActionEvent event) {
        listOfUsers.clear();
        readFirebase();
    }

    @FXML
    private void regRecord(ActionEvent event) {
        registerUser();
    }

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("/files/WebContainer.fxml");
    }

    // ADDED: menu handlers
    @FXML
    private void handleSignOut(ActionEvent event) {
        try {
            App.setRoot("/files/Login.fxml");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleExit(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    private void handleAbout(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Student Firebase Application");
        alert.setHeaderText("Student Firebase Application v1.0");
        alert.setContentText("Firebase-backed student management system.\nBuilt with JavaFX + Firestore.");
        alert.showAndWait();
    }

    // ADDED: upload profile picture to Firebase Storage
    @FXML
    private void handleUploadPicture(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(nameField.getScene().getWindow());
        if (selectedFile == null) return;

        setStatus("Uploading " + selectedFile.getName() + "...");

        new Thread(() -> {
            try {
                String blobName = "profile_pictures/" + UUID.randomUUID() + "_" + selectedFile.getName();
                String contentType = Files.probeContentType(selectedFile.toPath());
                if (contentType == null) contentType = "image/jpeg";

                InputStream inputStream = new FileInputStream(selectedFile);
                StorageClient.getInstance().bucket().create(blobName, inputStream, contentType);

                final String uploaded = selectedFile.getName();
                javafx.application.Platform.runLater(() -> {
                    profileLabel.setText("✅ " + uploaded);
                    setStatus("Profile picture uploaded successfully.");
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                javafx.application.Platform.runLater(() ->
                        setStatus("Upload failed: " + ex.getMessage()));
            }
        }).start();
    }

    public void addData() {
        String ageText = ageField.getText().trim();
        if (nameField.getText().trim().isEmpty() || majorField.getText().trim().isEmpty() || ageText.isEmpty()) {
            setStatus("Please fill in all fields before adding.");
            return;
        }

        DocumentReference docRef = App.fstore.collection("References").document(UUID.randomUUID().toString());

        Map<String, Object> data = new HashMap<>();
        data.put("Name", nameField.getText());
        data.put("Major", majorField.getText());
        //asynchronously write data
        data.put("Age", Integer.parseInt(ageText));
        ApiFuture<WriteResult> result = docRef.set(data);
        setStatus("Record added.");
    }

    public boolean readFirebase() {
        key = false;

        //asynchronously retrieve all documents
        ApiFuture<QuerySnapshot> future = App.fstore.collection("References").get();
        // future.get() blocks on response
        List<QueryDocumentSnapshot> documents;
        try {
            documents = future.get().getDocuments();
            if (documents.size() > 0) {
                System.out.println("Outing....");
                for (QueryDocumentSnapshot document : documents) {
                    System.out.println(document.getId() + " => " + document.getData().get("Name"));
                    person = new Person(String.valueOf(document.getData().get("Name")),
                            document.getData().get("Major").toString(),
                            Integer.parseInt(document.getData().get("Age").toString()));
                    listOfUsers.add(person);
                }
                setStatus("Loaded " + documents.size() + " record(s).");
            } else {
                System.out.println("No data");
                setStatus("No records found.");
            }
            key = true;
        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
            setStatus("Error loading data.");
        }
        return key;
    }

    public void sendVerificationEmail() {
        try {
            UserRecord user = App.fauth.getUser("name");
        } catch (Exception e) {
        }
    }

    public boolean registerUser() {
        UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                .setEmail("user@example.com")
                .setEmailVerified(false)
                .setPassword("secretPassword")
                .setPhoneNumber("+11234567890")
                .setDisplayName("John Doe")
                .setDisabled(false);

        UserRecord userRecord;
        try {
            userRecord = App.fauth.createUser(request);
            System.out.println("Successfully created new user: " + userRecord.getUid());
            setStatus("User registered: " + userRecord.getUid());
            return true;
        } catch (FirebaseAuthException ex) {
            setStatus("Registration failed.");
            return false;
        }
    }

    // ADDED: helper to update the status bar label
    private void setStatus(String message) {
        if (statusLabel != null) statusLabel.setText(message);
    }
}