module com.youtubearchiver.youtubearchiver
{
    requires javafx.media;
    requires javafx.controls;
    requires javafx.fxml;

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
    requires org.apache.commons.codec;
    requires org.snapfx;
    requires jdk.javadoc;
    requires jdk.jfr;
    requires org.apache.httpcomponents.httpclient;
    requires proto.google.common.protos;
    requires java.security.jgss;

    exports com.youtubearchiver.youtubearchiver;
    exports com.youtubearchiver.youtubearchiver.model;
    exports com.youtubearchiver.youtubearchiver.controller;
    exports com.youtubearchiver.youtubearchiver.dataModel;
    exports com.youtubearchiver.youtubearchiver.event;
    exports com.youtubearchiver.youtubearchiver.event.eventModel;
    exports com.youtubearchiver.youtubearchiver.service;
    exports com.youtubearchiver.youtubearchiver.ui;
    exports com.youtubearchiver.youtubearchiver.utility;
    exports com.youtubearchiver.youtubearchiver.dialog.service;
    exports com.youtubearchiver.youtubearchiver.dialog.model;
    exports com.youtubearchiver.youtubearchiver.dialog.controller;

    exports com.youtubearchiver.youtubearchiver.ui.customControl;
    exports com.youtubearchiver.youtubearchiver.controller.video;
    exports com.youtubearchiver.youtubearchiver.controller.channel;
    exports com.youtubearchiver.youtubearchiver.controller.comment;
    exports com.youtubearchiver.youtubearchiver.ui.customControl.event;

    opens com.youtubearchiver.youtubearchiver to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.ui to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.ui.customControl to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.controller to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.controller.video to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.controller.channel to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.controller.comment to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.dialog.controller to javafx.fxml;
    opens com.youtubearchiver.youtubearchiver.ui.entity to javafx.fxml;

    exports com.youtubearchiver.youtubearchiver.ui.entity;
    exports com.youtubearchiver.youtubearchiver.controller.event;

}