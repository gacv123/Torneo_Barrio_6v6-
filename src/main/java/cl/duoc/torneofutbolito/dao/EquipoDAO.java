package cl.duoc.torneofutbolito.dao;

import cl.duoc.torneofutbolito.model.Equipo;
import java.util.List;

public interface EquipoDAO {
    void guardar(Equipo equipo) throws PersistenciaException;
    void actualizar(Equipo equipo) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    Equipo buscarPorCodigo(String codigo) throws PersistenciaException;
    List<Equipo> listarTodos() throws PersistenciaException;
}