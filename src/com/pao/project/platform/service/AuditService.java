package com.pao.project.platform.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;

public class AuditService {

    private static AuditService instance;
    private static final String AUDIT_FILE = "audit.csv";
    private final ReentrantLock lock = new ReentrantLock();

    private AuditService() {
        java.io.File f = new java.io.File(AUDIT_FILE);
        if (!f.exists() || f.length() == 0) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
                pw.println("nume_actiune,timestamp");
            } catch (IOException e) {
                System.err.println("[AUDIT] Nu s-a putut initializa fisierul audit.csv: " + e.getMessage());
            }
        }
    }

    public static AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public void log(String numeActiune) {
        lock.lock();
        try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
            pw.println(numeActiune + "," + LocalDateTime.now());
        } catch (IOException e) {
            System.err.println("[AUDIT] Eroare la scriere in audit.csv: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
