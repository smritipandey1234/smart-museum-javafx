module com.museum.frontend {
    requires java.prefs;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires javafx.swing;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires java.net.http;

    opens com.museum.frontend to javafx.fxml;
    opens com.museum.frontend.controller to javafx.fxml;
    opens com.museum.frontend.model to com.fasterxml.jackson.databind, javafx.base;
    opens com.museum.frontend.util to com.fasterxml.jackson.databind, javafx.base;

    exports com.museum.frontend;
    exports com.museum.frontend.controller;
    exports com.museum.frontend.model;
    exports com.museum.frontend.util;
}
