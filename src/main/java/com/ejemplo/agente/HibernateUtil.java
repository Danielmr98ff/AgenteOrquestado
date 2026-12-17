package com.ejemplo.agente;


import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;


public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY =
            new Configuration().configure().buildSessionFactory();

    private HibernateUtil() {}

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void cerrar() {
        SESSION_FACTORY.close();
    }
}
