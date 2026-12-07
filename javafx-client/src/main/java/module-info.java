module ru.kafpin.javafxclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens ru.kafpin.javafxclient to javafx.fxml;
    opens ru.kafpin.javafxclient.controller to javafx.fxml;
    opens ru.kafpin.javafxclient.models to javafx.base, com.fasterxml.jackson.databind;

    exports ru.kafpin.javafxclient;
    exports ru.kafpin.javafxclient.models;
    exports ru.kafpin.javafxclient.dao;
    exports ru.kafpin.javafxclient.controller;
}
