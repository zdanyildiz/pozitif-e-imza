package com.globalpozitif.giblauncher.ui;

import com.globalpozitif.giblauncher.core.model.LoginResponse;
import com.globalpozitif.giblauncher.core.service.AuthService;
import com.globalpozitif.giblauncher.core.service.CredentialManager;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.function.Consumer;

public class LoginView {

    private static final String REGISTER_URL = "https://e-imza.globalpozitif.com.tr/tr/anasayfa/uyelik";
    private static final String HELP_URL = "https://e-imza.globalpozitif.com.tr";
    private static final String SUPPORT_EMAIL = "destek@globalpozitif.com.tr";

    private final AuthService authService;
    private final Consumer<LoginResponse> onSuccess;

    public LoginView(Consumer<LoginResponse> onSuccess) {
        this.authService = new AuthService();
        this.onSuccess = onSuccess;
    }

    public void show(Stage stage) {
        // --- Logo ---
        ImageView logoView = new ImageView();
        try {
            InputStream logoStream = getClass().getResourceAsStream("/images/logo.png");
            if (logoStream != null) {
                logoView.setImage(new Image(logoStream));
                logoView.setFitWidth(160);
                logoView.setPreserveRatio(true);
            }
        } catch (Exception e) {
            System.err.println("Logo yüklenemedi: " + e.getMessage());
        }

        Label titleLabel = new Label("Pozitif E-İmza & Mali Mühür Çalıştırıcı");
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(360);

        Label subtitleLabel = new Label("GİB e-Belge, e-Fatura ve e-Defter portalları için izole Java 17 başlatıcısı");
        subtitleLabel.getStyleClass().add("subtitle-label");
        subtitleLabel.setWrapText(true);
        subtitleLabel.setMaxWidth(360);

        Label trialBadge = new Label("90 Gün Ücretsiz Deneme");
        trialBadge.getStyleClass().add("trial-badge");

        VBox headerBox = new VBox(8, logoView, titleLabel, subtitleLabel, trialBadge);
        headerBox.setAlignment(Pos.CENTER);

        // --- Form ---
        Label emailLabel = new Label("E-Posta Adresi");
        emailLabel.getStyleClass().add("input-label");

        TextField emailField = new TextField();
        emailField.setPromptText("ornek@sirketiniz.com");
        emailField.getStyleClass().add("text-input");
        emailField.setMaxWidth(Double.MAX_VALUE);

        Label passwordLabel = new Label("Şifre");
        passwordLabel.getStyleClass().add("input-label");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Şifrenizi girin");
        passwordField.getStyleClass().add("text-input");
        passwordField.setMaxWidth(Double.MAX_VALUE);

        VBox formFields = new VBox(6, emailLabel, emailField, passwordLabel, passwordField);
        formFields.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(passwordLabel, new Insets(6, 0, 0, 0));

        Button loginButton = new Button("Giriş Yap");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setDefaultButton(true);

        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setMaxSize(22, 22);
        progressIndicator.managedProperty().bind(progressIndicator.visibleProperty());

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(360);
        messageLabel.getStyleClass().add("message-box");
        messageLabel.setVisible(false);
        messageLabel.managedProperty().bind(messageLabel.visibleProperty());

        // --- Primary Links ---
        Hyperlink registerLink = createWebLink("Ücretsiz Hesap Oluştur (90 Gün Deneme)", REGISTER_URL);
        Hyperlink announcementsLink = createWebLink("Duyurular & Yardım", HELP_URL);

        HBox primaryLinksBox = new HBox(12, registerLink, announcementsLink);
        primaryLinksBox.setAlignment(Pos.CENTER);

        // --- Cross-Product Links ---
        Region divider = new Region();
        divider.getStyleClass().add("divider");

        Label otherAppsTitle = new Label("Diğer Global Pozitif Uygulamaları");
        otherAppsTitle.getStyleClass().add("section-label");

        FlowPane crossLinksPane = new FlowPane(8, 8);
        crossLinksPane.setAlignment(Pos.CENTER);
        crossLinksPane.getChildren().addAll(
                createCrossLink("E-Defter", "https://e-defter.globalpozitif.com.tr"),
                createCrossLink("Pozitif Remote", "https://remote.globalpozitif.com.tr"),
                createCrossLink("Pozitif Asistan", "https://asistan.globalpozitif.com.tr"),
                createCrossLink("Tüm Çözümler", "https://globalpozitif.com.tr")
        );

        Hyperlink supportLink = createWebLink("Destek: " + SUPPORT_EMAIL, "mailto:" + SUPPORT_EMAIL);
        supportLink.getStyleClass().add("support-link");

        VBox footerBox = new VBox(8, divider, otherAppsTitle, crossLinksPane, supportLink);
        footerBox.setAlignment(Pos.CENTER);

        loginButton.setOnAction(e -> {
            String email = emailField.getText() != null ? emailField.getText().trim() : "";
            String password = passwordField.getText() != null ? passwordField.getText() : "";

            if (email.isEmpty() || password.isEmpty()) {
                showMessage(messageLabel, "Lütfen e-posta ve şifre alanlarını doldurun.", true);
                return;
            }

            loginButton.setDisable(true);
            emailField.setDisable(true);
            passwordField.setDisable(true);
            progressIndicator.setVisible(true);
            messageLabel.setVisible(false);

            Task<LoginResponse> loginTask = new Task<>() {
                @Override
                protected LoginResponse call() throws Exception {
                    return authService.login(email, password);
                }
            };

            loginTask.setOnSucceeded(event -> {
                LoginResponse response = loginTask.getValue();
                progressIndicator.setVisible(false);
                loginButton.setDisable(false);
                emailField.setDisable(false);
                passwordField.setDisable(false);

                if (response != null && "success".equals(response.getStatus())) {
                    CredentialManager credManager = new CredentialManager();
                    credManager.saveCredentials(email, password);

                    showMessage(messageLabel, "Giriş başarılı! Yönlendiriliyorsunuz...", false);
                    onSuccess.accept(response);
                } else {
                    String msg = (response != null && response.getMessage() != null)
                            ? response.getMessage()
                            : "Giriş başarısız.";
                    showMessage(messageLabel, msg, true);
                }
            });

            loginTask.setOnFailed(event -> {
                progressIndicator.setVisible(false);
                loginButton.setDisable(false);
                emailField.setDisable(false);
                passwordField.setDisable(false);
                Throwable ex = loginTask.getException();
                showMessage(messageLabel, "Bağlantı hatası: " + (ex != null ? ex.getMessage() : "Bilinmeyen hata"), true);
            });

            Thread loginThread = new Thread(loginTask);
            loginThread.setDaemon(true);
            loginThread.start();
        });

        VBox card = new VBox(14,
                headerBox,
                formFields,
                loginButton,
                progressIndicator,
                messageLabel,
                primaryLinksBox,
                footerBox
        );
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(26, 28, 22, 28));
        card.getStyleClass().add("card");
        card.setMaxWidth(416);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(20));

        Scene scene = new Scene(root, 460, 640);
        URL cssUrl = getClass().getResource("/styles/app.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setScene(scene);
        stage.setTitle("Pozitif E-İmza & Mali Mühür Çalıştırıcı - Giriş");
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    private void showMessage(Label messageLabel, String text, boolean isError) {
        messageLabel.getStyleClass().removeAll("message-error", "message-success");
        messageLabel.getStyleClass().add(isError ? "message-error" : "message-success");
        messageLabel.setText(text);
        messageLabel.setVisible(true);
    }

    private Hyperlink createWebLink(String text, String url) {
        Hyperlink link = new Hyperlink(text);
        link.setOnAction(e -> openExternalUrl(url));
        return link;
    }

    private Hyperlink createCrossLink(String text, String url) {
        Hyperlink link = createWebLink(text, url);
        link.getStyleClass().add("cross-link");
        return link;
    }

    private void openExternalUrl(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception ex) {
            System.err.println("Bağlantı açılamadı (" + url + "): " + ex.getMessage());
        }
    }
}
