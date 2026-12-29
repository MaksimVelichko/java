package com.example.timetracking;

import com.example.timetracking.config.AppContextListener;
import com.example.timetracking.servlet.AbsenceServlet;
import com.example.timetracking.servlet.EmployeeServlet;
import com.example.timetracking.servlet.SystemServlet;
import com.example.timetracking.servlet.TimeRecordServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

/**
 * Точка входа версии 3: запускает встроенный контейнер сервлетов Apache Tomcat.
 */
public class Main {

    public static void main(String[] args) throws LifecycleException {
        int port = Integer.parseInt(System.getProperty("server.port", "8080"));

        Tomcat tomcat = new Tomcat();
        File baseDir = new File("target/tomcat");
        if (!baseDir.exists() && !baseDir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать рабочую папку Tomcat: " + baseDir);
        }
        tomcat.setBaseDir(baseDir.getAbsolutePath());
        tomcat.setPort(port);

        Connector connector = tomcat.getConnector();
        connector.setURIEncoding("UTF-8");

        File docBase = new File("src/main/webapp");
        Context context = tomcat.addContext("", docBase.getAbsolutePath());
        context.addApplicationListener(AppContextListener.class.getName());

        Tomcat.addServlet(context, "EmployeeServlet", new EmployeeServlet());
        context.addServletMappingDecoded("/api/employees/*", "EmployeeServlet");

        Tomcat.addServlet(context, "AbsenceServlet", new AbsenceServlet());
        context.addServletMappingDecoded("/api/absences/*", "AbsenceServlet");

        Tomcat.addServlet(context, "TimeRecordServlet", new TimeRecordServlet());
        context.addServletMappingDecoded("/api/time-records/*", "TimeRecordServlet");

        Tomcat.addServlet(context, "SystemServlet", new SystemServlet());
        context.addServletMappingDecoded("/api/system/*", "SystemServlet");

        tomcat.start();
        System.out.println("Time Tracking API запущен на http://localhost:" + port);
        System.out.println("Проверка состояния: GET http://localhost:" + port + "/api/system/health");
        tomcat.getServer().await();
    }
}
