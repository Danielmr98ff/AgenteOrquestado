package com.ejemplo.agente;


import org.hibernate.SessionFactory;

import java.util.List;

public class AlumnoRepository {

    private final SessionFactory sessionFactory;

    public AlumnoRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Alumno guardar(Alumno alumno) {
        sessionFactory.inTransaction(session -> session.persist(alumno));
        return alumno;
    }

    public List<Alumno> listarTodos() {
        return sessionFactory.fromSession(session ->
                session.createQuery(
                        "select distinct a from Alumno a left join fetch a.notas order by a.nombre",
                        Alumno.class).getResultList());
    }

    public List<Alumno> buscarPorNombre(String nombre) {
        return sessionFactory.fromSession(session ->
                session.createQuery(
                                "select distinct a from Alumno a left join fetch a.notas " +
                                        "where lower(a.nombre) like :patron order by a.nombre",
                                Alumno.class)
                        .setParameter("patron", "%" + nombre.toLowerCase() + "%")
                        .getResultList());
    }
}