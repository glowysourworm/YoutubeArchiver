module com.youtubearchiver.youtubearchiver
{
    requires javafx.media;
    requires javafx.controls;
    requires javafx.fxml;

    requires jfx.incubator.richtext;

    requires com.google.common;
    requires com.google.api.client.auth;
    requires com.google.api.services.youtube;

    requires org.apache.httpcomponents.httpcore;
    requires org.controlsfx.controls;
    requires org.hibernate.orm.core;
    requires org.kordamp.ikonli.javafx;

    requires jdk.compiler;
    requires jdk.xml.dom;

    requires jakarta.persistence;
    requires java.desktop;
    requires java.management;
    requires java.naming;
    requires jsr305;

    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.fontawesome;

    requires tools.jackson.databind;

    requires YoutubeArchiverDatabase;

    exports com.youtubearchiver.youtubearchiver;
    exports com.youtubearchiver.youtubearchiver.Model;
    exports com.youtubearchiver.youtubearchiver.Controller;
    exports com.youtubearchiver.youtubearchiver.DataModel;
    exports com.youtubearchiver.youtubearchiver.Event;
    exports com.youtubearchiver.youtubearchiver.Controller.Interface;
    exports com.youtubearchiver.youtubearchiver.Service;
    exports com.youtubearchiver.youtubearchiver.UI;
    exports com.youtubearchiver.youtubearchiver.Utility;
    exports com.youtubearchiver.youtubearchiver.Dialog.Service;
    exports com.youtubearchiver.youtubearchiver.Dialog.Model;
    exports com.youtubearchiver.youtubearchiver.Dialog.Controller;

    opens com.youtubearchiver.youtubearchiver to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.Controller to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.Dialog.Controller to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.Controller.Interface to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.UI to javafx.fxml;
}