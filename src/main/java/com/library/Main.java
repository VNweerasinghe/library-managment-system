package com.library;

import com.library.repository.HibernateLibraryRepository;
import com.library.repository.LibraryRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.sql.SQLException;

public class Main extends Application {
    private LibraryRepository libraryRepository;

    @Override
    public void start(Stage stage) throws Exception {
        Path databasePath = Path.of(
                System.getProperty("user.home"),
                ".library-management-system",
                "library.db");
        libraryRepository = new HibernateLibraryRepository(databasePath);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        loader.setControllerFactory(this::createController);
        Scene scene = new Scene(loader.load(), 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        stage.setUserData(libraryRepository);
        stage.setTitle("Library Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setOnCloseRequest(event -> libraryRepository.close());
        stage.show();
    }

    private Object createController(Class<?> controllerType) {
        if (controllerType == DashboardController.class) {
            return new DashboardController(libraryRepository);
        }
        try {
            return controllerType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Could not create controller: " + controllerType.getName(),
                    exception);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
